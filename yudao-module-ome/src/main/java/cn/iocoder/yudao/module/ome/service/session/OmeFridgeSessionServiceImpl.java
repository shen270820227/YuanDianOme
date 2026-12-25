package cn.iocoder.yudao.module.ome.service.session;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.ome.controller.app.device.vo.AppOmeDeviceEventReqVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeDeviceDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeDeviceShadowDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.session.OmeFridgeSessionDO;
import cn.iocoder.yudao.module.ome.dal.mysql.device.OmeDeviceMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.device.OmeDeviceShadowMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.session.OmeFridgeSessionMapper;
import cn.iocoder.yudao.module.ome.enums.OmeEventTopicConstants;
import cn.iocoder.yudao.module.ome.enums.OmeSessionStatusEnum;
import cn.iocoder.yudao.module.ome.service.admin.OmeOpsSettingService;
import cn.iocoder.yudao.module.ome.service.device.OmeDeviceService;
import cn.iocoder.yudao.module.ome.service.device.OmeDeviceReleaseService;
import cn.iocoder.yudao.module.ome.service.device.OmeDeviceShadowService;
import cn.iocoder.yudao.module.ome.service.event.OmeDomainEventPublisher;
import cn.iocoder.yudao.module.ome.service.guard.OmeAlertService;
import cn.iocoder.yudao.module.ome.service.home.OmeHomeService;
import cn.iocoder.yudao.module.ome.service.pipeline.OmeVisionPipelineService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.ome.enums.ErrorCodeConstants.DEVICE_NOT_EXISTS;
import static cn.iocoder.yudao.module.ome.enums.ErrorCodeConstants.DEVICE_RELEASED;
import static cn.iocoder.yudao.module.ome.enums.ErrorCodeConstants.SESSION_NOT_EXISTS;
import static cn.iocoder.yudao.module.ome.enums.ErrorCodeConstants.SESSION_ZONE_UNSUPPORTED;

@Service
@Validated
public class OmeFridgeSessionServiceImpl implements OmeFridgeSessionService {

    /** 忘关门告警阈值：冷藏门持续开启达到该秒数后告警 */
    private static final long DOOR_OPEN_TIMEOUT_SECONDS = 90L;

    @Resource
    private OmeFridgeSessionMapper sessionMapper;
    @Resource
    private OmeDeviceMapper deviceMapper;
    @Resource
    private OmeDeviceShadowMapper shadowMapper;
    @Resource
    private OmeDeviceService deviceService;
    @Resource
    private OmeDeviceShadowService shadowService;
    @Resource
    private OmeDeviceReleaseService deviceReleaseService;
    @Resource
    private OmeHomeService homeService;
    @Resource
    private OmeDomainEventPublisher eventPublisher;
    @Resource
    private OmeVisionPipelineService visionPipelineService;
    @Resource
    private OmeOpsSettingService opsSettingService;
    @Resource
    private OmeAlertService alertService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OmeFridgeSessionDO ingestDeviceEvent(AppOmeDeviceEventReqVO reqVO) {
        OmeDeviceDO device = resolveEventDevice(reqVO);
        if (device == null) {
            if (StrUtil.isNotBlank(reqVO.getDeviceSn()) && deviceReleaseService.isReleased(reqVO.getDeviceSn().trim())) {
                throw exception(DEVICE_RELEASED);
            }
            throw exception(DEVICE_NOT_EXISTS);
        }
        String zone = StrUtil.blankToDefault(reqVO.getZone(), "cold_front");
        if ("freezer".equals(zone) && ("door_opened".equals(reqVO.getType()) || "door_closed".equals(reqVO.getType()))) {
            throw exception(SESSION_ZONE_UNSUPPORTED);
        }
        String doorState = "heartbeat".equals(reqVO.getType()) ? null
                : "door_opened".equals(reqVO.getType()) ? "open"
                : "door_closed".equals(reqVO.getType()) ? "closed" : null;
        if ("last_gasp".equals(reqVO.getType())) {
            // 断电离线事件不再把设备标成在线
            shadowService.markOffline(device.getId());
        } else {
            shadowService.markHeartbeat(device.getId(), doorState, reqVO.getPower(), reqVO.getBattery(), null,
                    reqVO.getSignal());
        }
        eventPublisher.publish(OmeEventTopicConstants.DEVICE_EVENT, reqVO.getEventId(), Map.of(
                "deviceId", device.getId(),
                "homeId", device.getHomeId(),
                "type", reqVO.getType(),
                "zone", zone
        ));

        handlePowerEvent(device, reqVO);
        handleDoorAlertOnHeartbeat(device, reqVO);

        if ("door_opened".equals(reqVO.getType())) {
            return openSession(device, reqVO, zone);
        }
        if ("door_closed".equals(reqVO.getType())) {
            return closeSession(device, reqVO);
        }
        return null;
    }

    private OmeDeviceDO resolveEventDevice(AppOmeDeviceEventReqVO reqVO) {
        if (reqVO.getDeviceId() != null) {
            OmeDeviceDO device = deviceMapper.selectById(reqVO.getDeviceId());
            if (device != null && !"bound".equals(device.getStatus())) {
                return null;
            }
            if (device != null && StrUtil.isNotBlank(reqVO.getDeviceSn())
                    && !reqVO.getDeviceSn().trim().equalsIgnoreCase(device.getSn())) {
                return null;
            }
            return device;
        }
        if (StrUtil.isNotBlank(reqVO.getDeviceSn())) {
            return deviceMapper.selectBoundBySn(reqVO.getDeviceSn().trim());
        }
        return null;
    }

    private void handlePowerEvent(OmeDeviceDO device, AppOmeDeviceEventReqVO reqVO) {
        if (!"power".equals(reqVO.getType()) && !"last_gasp".equals(reqVO.getType())) {
            return;
        }
        if (!opsSettingService.isPowerAlertEnabled()) {
            // 停电告警开关关闭时不产生告警，供电恢复时仍关闭历史未处理告警
            if ("power".equals(reqVO.getType()) && "wall_usb".equalsIgnoreCase(reqVO.getPower())) {
                alertService.closeOpenAlerts(device.getId(), "offline");
            }
            return;
        }
        boolean restored = "power".equals(reqVO.getType()) && "wall_usb".equalsIgnoreCase(reqVO.getPower());
        if (restored) {
            alertService.closeOpenAlerts(device.getId(), "offline");
            return;
        }
        String power = StrUtil.blankToDefault(reqVO.getPower(), "");
        String detail;
        if ("last_gasp".equals(reqVO.getType())) {
            detail = "设备上报断电离线（last_gasp），请检查供电";
        } else if ("battery".equalsIgnoreCase(power)) {
            detail = "设备已切换为电池供电，请检查供电";
        } else {
            detail = "设备上报供电异常，请检查供电";
        }
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("eventType", reqVO.getType());
        payload.put("power", power);
        if (reqVO.getBattery() != null) {
            payload.put("battery", reqVO.getBattery());
        }
        alertService.raiseAlert(device.getHomeId(), device.getId(), "offline", "critical", detail, payload);
    }

    private void handleDoorAlertOnHeartbeat(OmeDeviceDO device, AppOmeDeviceEventReqVO reqVO) {
        if (!"heartbeat".equals(reqVO.getType()) || !opsSettingService.isDoorAlertEnabled()) {
            return;
        }
        OmeFridgeSessionDO open = sessionMapper.selectLatestOpenByDeviceId(device.getId());
        if (open == null || open.getOpenedAt() == null) {
            return;
        }
        long seconds = Duration.between(open.getOpenedAt(), LocalDateTime.now()).getSeconds();
        if (seconds < DOOR_OPEN_TIMEOUT_SECONDS) {
            return;
        }
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sessionNo", StrUtil.blankToDefault(open.getSessionNo(), ""));
        payload.put("openSeconds", seconds);
        alertService.raiseAlert(device.getHomeId(), device.getId(), "door_open_timeout", "warn",
                "冷藏门已开启超过 " + DOOR_OPEN_TIMEOUT_SECONDS + " 秒未关闭（已开启 " + seconds + " 秒）",
                payload);
    }

    private OmeFridgeSessionDO openSession(OmeDeviceDO device, AppOmeDeviceEventReqVO reqVO, String zone) {
        String sessionNo = StrUtil.blankToDefault(reqVO.getSessionNo(), "ses_" + IdUtil.getSnowflakeNextIdStr());
        OmeFridgeSessionDO exists = sessionMapper.selectBySessionNo(sessionNo);
        if (exists != null) {
            return exists;
        }
        OmeFridgeSessionDO session = OmeFridgeSessionDO.builder()
                .sessionNo(sessionNo)
                .deviceId(device.getId())
                .homeId(device.getHomeId())
                .zone(zone)
                .status(OmeSessionStatusEnum.CAPTURING.getStatus())
                .openedAt(LocalDateTime.now())
                .build();
        sessionMapper.insert(session);
        OmeDeviceShadowDO shadow = shadowService.getOrCreateShadow(device.getId());
        OmeDeviceShadowDO update = new OmeDeviceShadowDO();
        update.setId(shadow.getId());
        update.setLastSessionId(session.getId());
        update.setDoorState("open");
        shadowMapper.updateById(update);
        return session;
    }

    private OmeFridgeSessionDO closeSession(OmeDeviceDO device, AppOmeDeviceEventReqVO reqVO) {
        OmeFridgeSessionDO session = StrUtil.isNotBlank(reqVO.getSessionNo())
                ? sessionMapper.selectBySessionNo(reqVO.getSessionNo())
                : sessionMapper.selectLatestByHomeId(device.getHomeId());
        if (session == null) {
            throw exception(SESSION_NOT_EXISTS);
        }
        LocalDateTime closedAt = LocalDateTime.now();
        OmeFridgeSessionDO update = new OmeFridgeSessionDO();
        update.setId(session.getId());
        update.setClosedAt(closedAt);
        update.setStatus(OmeSessionStatusEnum.PROCESSING.getStatus());
        sessionMapper.updateById(update);
        session.setClosedAt(closedAt);
        session.setStatus(update.getStatus());
        // 忘关门提醒：若关门时本次开启已达到阈值且之前未告警，补一条超时告警记录
        if (opsSettingService.isDoorAlertEnabled() && session.getOpenedAt() != null) {
            long seconds = Duration.between(session.getOpenedAt(), closedAt).getSeconds();
            if (seconds >= DOOR_OPEN_TIMEOUT_SECONDS) {
                Map<String, Object> payload = new LinkedHashMap<>();
                payload.put("sessionNo", StrUtil.blankToDefault(session.getSessionNo(), ""));
                payload.put("openSeconds", seconds);
                alertService.raiseAlert(device.getHomeId(), device.getId(), "door_open_timeout", "warn",
                        "本次冷藏门开启 " + seconds + " 秒，超过 " + DOOR_OPEN_TIMEOUT_SECONDS + " 秒未关门阈值",
                        payload);
            }
        }
        visionPipelineService.processSession(session.getId());
        return sessionMapper.selectById(session.getId());
    }

    @Override
    public OmeFridgeSessionDO getSession(Long userId, Long id) {
        OmeFridgeSessionDO session = sessionMapper.selectById(id);
        if (session == null) {
            throw exception(SESSION_NOT_EXISTS);
        }
        homeService.validateHomeAccess(userId, session.getHomeId());
        return session;
    }

    @Override
    public OmeFridgeSessionDO getSessionByNo(String sessionNo) {
        return sessionMapper.selectBySessionNo(sessionNo);
    }

    @Override
    public void confirmSession(Long userId, Long id) {
        OmeFridgeSessionDO session = getSession(userId, id);
        OmeFridgeSessionDO update = new OmeFridgeSessionDO();
        update.setId(session.getId());
        update.setStatus(OmeSessionStatusEnum.DONE.getStatus());
        sessionMapper.updateById(update);
    }
}

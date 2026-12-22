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
import cn.iocoder.yudao.module.ome.service.device.OmeDeviceService;
import cn.iocoder.yudao.module.ome.service.device.OmeDeviceShadowService;
import cn.iocoder.yudao.module.ome.service.event.OmeDomainEventPublisher;
import cn.iocoder.yudao.module.ome.service.home.OmeHomeService;
import cn.iocoder.yudao.module.ome.service.pipeline.OmeVisionPipelineService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.ome.enums.ErrorCodeConstants.DEVICE_NOT_EXISTS;
import static cn.iocoder.yudao.module.ome.enums.ErrorCodeConstants.SESSION_NOT_EXISTS;
import static cn.iocoder.yudao.module.ome.enums.ErrorCodeConstants.SESSION_ZONE_UNSUPPORTED;

@Service
@Validated
public class OmeFridgeSessionServiceImpl implements OmeFridgeSessionService {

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
    private OmeHomeService homeService;
    @Resource
    private OmeDomainEventPublisher eventPublisher;
    @Resource
    private OmeVisionPipelineService visionPipelineService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OmeFridgeSessionDO ingestDeviceEvent(AppOmeDeviceEventReqVO reqVO) {
        OmeDeviceDO device = deviceMapper.selectById(reqVO.getDeviceId());
        if (device == null) {
            throw exception(DEVICE_NOT_EXISTS);
        }
        String zone = StrUtil.blankToDefault(reqVO.getZone(), "cold_front");
        if ("freezer".equals(zone) && ("door_opened".equals(reqVO.getType()) || "door_closed".equals(reqVO.getType()))) {
            throw exception(SESSION_ZONE_UNSUPPORTED);
        }
        String doorState = "heartbeat".equals(reqVO.getType()) ? null
                : "door_opened".equals(reqVO.getType()) ? "open"
                : "door_closed".equals(reqVO.getType()) ? "closed" : null;
        shadowService.markHeartbeat(device.getId(), doorState, reqVO.getPower(), reqVO.getBattery(), null);
        eventPublisher.publish(OmeEventTopicConstants.DEVICE_EVENT, reqVO.getEventId(), Map.of(
                "deviceId", device.getId(),
                "homeId", device.getHomeId(),
                "type", reqVO.getType(),
                "zone", zone
        ));

        if ("door_opened".equals(reqVO.getType())) {
            return openSession(device, reqVO, zone);
        }
        if ("door_closed".equals(reqVO.getType())) {
            return closeSession(device, reqVO);
        }
        return null;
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
        OmeFridgeSessionDO update = new OmeFridgeSessionDO();
        update.setId(session.getId());
        update.setClosedAt(LocalDateTime.now());
        update.setStatus(OmeSessionStatusEnum.PROCESSING.getStatus());
        sessionMapper.updateById(update);
        session.setClosedAt(update.getClosedAt());
        session.setStatus(update.getStatus());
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

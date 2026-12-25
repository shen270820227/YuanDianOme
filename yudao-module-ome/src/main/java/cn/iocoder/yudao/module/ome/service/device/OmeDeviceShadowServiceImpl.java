package cn.iocoder.yudao.module.ome.service.device;

import cn.hutool.core.util.BooleanUtil;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeDeviceShadowDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeInstallCheckDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeDeviceDO;
import cn.iocoder.yudao.module.ome.dal.mysql.device.OmeDeviceMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.device.OmeDeviceShadowMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.device.OmeInstallCheckMapper;
import cn.iocoder.yudao.module.ome.service.home.OmeHomeService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.ome.enums.ErrorCodeConstants.DEVICE_NOT_EXISTS;

@Service
@Validated
public class OmeDeviceShadowServiceImpl implements OmeDeviceShadowService {

    @Resource
    private OmeDeviceShadowMapper shadowMapper;
    @Resource
    private OmeInstallCheckMapper installCheckMapper;
    @Resource
    private OmeDeviceMapper deviceMapper;
    @Resource
    private OmeHomeService homeService;

    private void validateDeviceAccess(Long userId, Long deviceId) {
        OmeDeviceDO device = deviceMapper.selectById(deviceId);
        if (device == null) {
            throw exception(DEVICE_NOT_EXISTS);
        }
        homeService.validateHomeAccess(userId, device.getHomeId());
    }

    @Override
    public OmeDeviceShadowDO getOrCreateShadow(Long deviceId) {
        OmeDeviceShadowDO shadow = shadowMapper.selectByDeviceId(deviceId);
        if (shadow != null) {
            return shadow;
        }
        shadow = OmeDeviceShadowDO.builder()
                .deviceId(deviceId)
                .online(false)
                .doorState("unknown")
                .installStatus("pending")
                .version(0)
                .desiredJson("{}")
                .reportedJson("{}")
                .build();
        shadowMapper.insert(shadow);
        return shadow;
    }

    @Override
    public OmeDeviceShadowDO getShadow(Long userId, Long deviceId) {
        validateDeviceAccess(userId, deviceId);
        return getOrCreateShadow(deviceId);
    }

    @Override
    public List<OmeDeviceShadowDO> listOnlineShadows() {
        return shadowMapper.selectList(new LambdaQueryWrapperX<OmeDeviceShadowDO>()
                .eq(OmeDeviceShadowDO::getOnline, true));
    }

    @Override
    public void markHeartbeat(Long deviceId, String doorState, String powerSource, Integer battery, String reportedJson,
                              Integer wifiRssi) {
        OmeDeviceShadowDO shadow = getOrCreateShadow(deviceId);
        OmeDeviceShadowDO update = new OmeDeviceShadowDO();
        update.setId(shadow.getId());
        update.setOnline(true);
        update.setLastHeartbeatAt(LocalDateTime.now());
        if (doorState != null) {
            update.setDoorState(doorState);
        }
        if (powerSource != null) {
            update.setPowerSource(powerSource);
        }
        if (battery != null) {
            update.setBattery(battery);
        }
        if (wifiRssi != null) {
            update.setWifiRssi(wifiRssi);
        }
        if (reportedJson != null) {
            update.setReportedJson(reportedJson);
        }
        update.setVersion(shadow.getVersion() == null ? 1 : shadow.getVersion() + 1);
        shadowMapper.updateById(update);
        // 设备有心跳上报即视为在线，同步更新设备主表，避免设备列表与影子状态不一致
        OmeDeviceDO deviceUpdate = new OmeDeviceDO();
        deviceUpdate.setId(deviceId);
        deviceUpdate.setOnline(true);
        deviceMapper.updateById(deviceUpdate);
    }

    @Override
    public void markOffline(Long deviceId) {
        OmeDeviceShadowDO shadow = getOrCreateShadow(deviceId);
        OmeDeviceShadowDO update = new OmeDeviceShadowDO();
        update.setId(shadow.getId());
        update.setOnline(false);
        update.setVersion(shadow.getVersion() == null ? 1 : shadow.getVersion() + 1);
        shadowMapper.updateById(update);
        OmeDeviceDO deviceUpdate = new OmeDeviceDO();
        deviceUpdate.setId(deviceId);
        deviceUpdate.setOnline(false);
        deviceMapper.updateById(deviceUpdate);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OmeInstallCheckDO installCheck(Long userId, Long deviceId, OmeInstallCheckDO req) {
        validateDeviceAccess(userId, deviceId);
        boolean ok = BooleanUtil.isTrue(req.getCameraOk())
                && BooleanUtil.isTrue(req.getTofOk())
                && BooleanUtil.isTrue(req.getMicOk())
                && BooleanUtil.isTrue(req.getSpeakerOk())
                && BooleanUtil.isTrue(req.getNetworkOk());
        OmeInstallCheckDO check = OmeInstallCheckDO.builder()
                .deviceId(deviceId)
                .cameraOk(req.getCameraOk())
                .tofOk(req.getTofOk())
                .micOk(req.getMicOk())
                .speakerOk(req.getSpeakerOk())
                .networkOk(req.getNetworkOk())
                .resultJson(req.getResultJson() != null ? req.getResultJson() : JsonUtils.toJsonString(req))
                .result(ok ? "pass" : "fail")
                .build();
        installCheckMapper.insert(check);
        OmeDeviceShadowDO shadow = getOrCreateShadow(deviceId);
        OmeDeviceShadowDO update = new OmeDeviceShadowDO();
        update.setId(shadow.getId());
        update.setInstallStatus(ok ? "ok" : "fail");
        update.setVersion(shadow.getVersion() == null ? 1 : shadow.getVersion() + 1);
        shadowMapper.updateById(update);
        return check;
    }

    @Override
    public void enqueueCommand(Long userId, Long deviceId, String commandJson) {
        validateDeviceAccess(userId, deviceId);
        OmeDeviceShadowDO shadow = getOrCreateShadow(deviceId);
        OmeDeviceShadowDO update = new OmeDeviceShadowDO();
        update.setId(shadow.getId());
        update.setDesiredJson(commandJson);
        update.setVersion(shadow.getVersion() == null ? 1 : shadow.getVersion() + 1);
        shadowMapper.updateById(update);
    }
}

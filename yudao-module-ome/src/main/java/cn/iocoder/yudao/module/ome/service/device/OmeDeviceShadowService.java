package cn.iocoder.yudao.module.ome.service.device;

import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeDeviceShadowDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeInstallCheckDO;

public interface OmeDeviceShadowService {

    OmeDeviceShadowDO getOrCreateShadow(Long deviceId);

    OmeDeviceShadowDO getShadow(Long userId, Long deviceId);

    void markHeartbeat(Long deviceId, String doorState, String powerSource, Integer battery, String reportedJson);

    /**
     * 标记设备离线（例如收到断电 last_gasp 或心跳超时）
     */
    void markOffline(Long deviceId);

    OmeInstallCheckDO installCheck(Long userId, Long deviceId, OmeInstallCheckDO req);

    void enqueueCommand(Long userId, Long deviceId, String commandJson);
}

package cn.iocoder.yudao.module.ome.job.device;

import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeDeviceShadowDO;
import cn.iocoder.yudao.module.ome.framework.config.OmeProperties;
import cn.iocoder.yudao.module.ome.service.device.OmeDeviceShadowService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 心跳超时兜底：设备配网成功会先乐观在线，之后每 30 秒心跳续期；
 * 超过配置的时间没有心跳（断电/WiFi 断开等异常）才自动置离线。
 */
@Component
@Slf4j
public class OmeDeviceOnlineWatchdogJob {

    @Resource
    private OmeDeviceShadowService shadowService;
    @Resource
    private OmeProperties omeProperties;

    @Scheduled(fixedDelayString = "${ome.device.heartbeat-check-interval-ms:30000}")
    public void markStaleDevicesOffline() {
        // 定时线程没有 HTTP 请求的 tenant context；全局巡检需显式忽略租户过滤。
        TenantUtils.executeIgnore(this::markStaleDevicesOfflineInternal);
    }

    private void markStaleDevicesOfflineInternal() {
        Integer configured = omeProperties.getDevice().getHeartbeatTimeoutSeconds();
        int timeoutSeconds = configured == null || configured < 1 ? 120 : configured;
        LocalDateTime cutoff = LocalDateTime.now().minusSeconds(timeoutSeconds);
        List<OmeDeviceShadowDO> onlineShadows = shadowService.listOnlineShadows();
        for (OmeDeviceShadowDO shadow : onlineShadows) {
            if (shadow.getLastHeartbeatAt() != null && !shadow.getLastHeartbeatAt().isBefore(cutoff)) {
                continue;
            }
            shadowService.markOffline(shadow.getDeviceId());
            log.warn("[OmeDeviceOnlineWatchdogJob][deviceId({}) lastHeartbeatAt({}) 超过 {} 秒无心跳，置为离线]",
                    shadow.getDeviceId(), shadow.getLastHeartbeatAt(), timeoutSeconds);
        }
    }
}

package cn.iocoder.yudao.module.ome.framework.mqtt;

import cn.iocoder.yudao.module.ome.enums.OmeMqttTopicConstants;
import cn.iocoder.yudao.module.ome.framework.config.OmeProperties;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * MQTT 接入。默认关闭，设备事件先走 HTTP 归一化入口；
 * 接入 EMQX 后在此订阅 up/event、up/telemetry，并下发 cmd / ota / shadow。
 */
@Component
@Slf4j
public class OmeMqttGateway {

    @Resource
    private OmeProperties omeProperties;

    public void startIfEnabled() {
        if (!Boolean.TRUE.equals(omeProperties.getMqtt().getEnabled())) {
            log.info("[OmeMqttGateway] MQTT 未启用，控制面暂由 /ome/device/events 接入。broker={}",
                    omeProperties.getMqtt().getBrokerUrl());
            return;
        }
        log.info("[OmeMqttGateway] 预留 EMQX 连接：{} topics={}, {}, {}",
                omeProperties.getMqtt().getBrokerUrl(),
                OmeMqttTopicConstants.UP_EVENT,
                OmeMqttTopicConstants.DOWN_CMD,
                OmeMqttTopicConstants.SHADOW);
    }
}

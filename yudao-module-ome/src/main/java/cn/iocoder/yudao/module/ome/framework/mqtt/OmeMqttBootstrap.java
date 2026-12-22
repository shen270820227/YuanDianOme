package cn.iocoder.yudao.module.ome.framework.mqtt;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

@Component
public class OmeMqttBootstrap {

    @Resource
    private OmeMqttGateway mqttGateway;

    @PostConstruct
    public void init() {
        mqttGateway.startIfEnabled();
    }
}

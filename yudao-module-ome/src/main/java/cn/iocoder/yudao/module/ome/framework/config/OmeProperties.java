package cn.iocoder.yudao.module.ome.framework.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "ome")
public class OmeProperties {

    private Device device = new Device();
    private Media media = new Media();
    private Confidence confidence = new Confidence();
    private Mqtt mqtt = new Mqtt();
    private Voice voice = new Voice();

    @Data
    public static class Device {
        /** 设备 HTTP 接入密钥，必须通过配置或环境变量提供。 */
        private String ingestSecret;
    }

    @Data
    public static class Media {
        private Integer presignExpireSeconds = 600;
        private String rawPrefix = "raw";
    }

    @Data
    public static class Confidence {
        /** 高置信度静默入库 */
        private Integer high = 90;
        /** 中置信度开口确认 */
        private Integer mid = 60;
        /** 每次会话最多追问条数 */
        private Integer maxClarifyPerSession = 3;
    }

    @Data
    public static class Mqtt {
        private Boolean enabled = false;
        private String brokerUrl = "tcp://127.0.0.1:1883";
        private String clientId = "yuandianome-server";
    }

    @Data
    public static class Voice {
        /** 流式语音 WebSocket 路径预留 */
        private String websocketPath = "/ome/voice/ws";
    }
}

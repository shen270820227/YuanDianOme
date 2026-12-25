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
    private Quota quota = new Quota();
    private Mqtt mqtt = new Mqtt();
    private Voice voice = new Voice();

    @Data
    public static class Device {
        /** 设备 HTTP 接入密钥，必须通过配置或环境变量提供。 */
        private String ingestSecret;
        /** 超过该秒数没有心跳则自动置离线（例如 WiFi 断开、设备断电） */
        private Integer heartbeatTimeoutSeconds = 120;
        /** 离线巡检任务的执行周期（毫秒） */
        private Long heartbeatCheckIntervalMs = 30000L;
    }

    @Data
    public static class Media {
        private Integer presignExpireSeconds = 600;
        private String rawPrefix = "raw";
        /** 回看视频服务对客户端可达的基础地址，真机预览需配置为电脑局域网 IP */
        private String replayBaseUrl = "http://127.0.0.1:3000";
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
    public static class Quota {
        /** 每户每月云端识别次数 */
        private Integer recogLimit = 60;
        /** 每户每月 ASR 开放句条数 */
        private Integer asrLimit = 60;
        /** 每户每月菜谱生成次数 */
        private Integer recipeLimit = 25;
        /** 户月成本目标（元） */
        private Integer costTarget = 4;
        /** 户月成本上限（元） */
        private Integer costLimit = 5;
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

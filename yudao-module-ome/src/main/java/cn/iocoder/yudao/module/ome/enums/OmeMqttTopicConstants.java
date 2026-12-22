package cn.iocoder.yudao.module.ome.enums;

/**
 * 架构 4.3 MQTT 主题。设备主动出站连接，手机不直连设备。
 */
public interface OmeMqttTopicConstants {

    String UP_EVENT = "device/%s/up/event";
    String UP_TELEMETRY = "device/%s/up/telemetry";
    String DOWN_CMD = "device/%s/down/cmd";
    String DOWN_OTA = "device/%s/down/ota";
    String SHADOW = "device/%s/shadow";
}

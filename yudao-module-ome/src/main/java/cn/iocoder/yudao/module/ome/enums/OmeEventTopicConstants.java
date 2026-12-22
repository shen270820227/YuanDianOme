package cn.iocoder.yudao.module.ome.enums;

/**
 * 架构 5.1 事件 Topic。MVP 使用 Redis Streams，后续可替换 Kafka / RocketMQ。
 */
public interface OmeEventTopicConstants {

    String DEVICE_EVENT = "fridge.device.event";
    String MEDIA_UPLOADED = "fridge.media.uploaded";
    String OBSERVATION_CREATED = "fridge.observation.created";
    String BELIEF_UPDATED = "fridge.belief.updated";
    String CLARIFICATION_REQUESTED = "fridge.clarification.requested";
    String CLARIFICATION_ANSWERED = "fridge.clarification.answered";
    String VOICE_INTERACTION = "fridge.voice.interaction";
    String INVENTORY_DELTA = "fridge.inventory.delta";
    String SHOPPING_LIST_UPDATED = "fridge.shopping_list.updated";
    String ORDER_UPDATED = "fridge.order.updated";
    String ALERT_TRIGGERED = "fridge.alert.triggered";
    String REPORT_GENERATED = "fridge.report.generated";
    String NOTIFICATION_REQUESTED = "fridge.notification.requested";
}

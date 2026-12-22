package cn.iocoder.yudao.module.ome.service.event;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.ome.dal.dataobject.event.OmeDomainEventDO;
import cn.iocoder.yudao.module.ome.dal.mysql.event.OmeDomainEventMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * MVP 事件总线：落库幂等 + Redis Stream。后续可替换 Kafka / RocketMQ。
 */
@Service
@Slf4j
public class OmeDomainEventPublisher {

    public static final String STREAM_KEY = "ome:domain-event";

    @Resource
    private OmeDomainEventMapper domainEventMapper;
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    public String publish(String topic, String eventId, Map<String, Object> payload) {
        String id = StrUtil.blankToDefault(eventId, "evt_" + IdUtil.getSnowflakeNextIdStr());
        if (domainEventMapper.selectByEventId(id) != null) {
            return id;
        }
        String payloadJson = JsonUtils.toJsonString(payload);
        domainEventMapper.insert(OmeDomainEventDO.builder()
                .eventId(id)
                .topic(topic)
                .payloadJson(payloadJson)
                .status("published")
                .build());
        try {
            stringRedisTemplate.opsForStream().add(STREAM_KEY, Map.of(
                    "eventId", id,
                    "topic", topic,
                    "payload", payloadJson
            ));
        } catch (Exception ex) {
            log.warn("[publish][topic({}) eventId({}) Redis Stream 写入失败，已落库可补偿]", topic, id, ex);
        }
        return id;
    }
}

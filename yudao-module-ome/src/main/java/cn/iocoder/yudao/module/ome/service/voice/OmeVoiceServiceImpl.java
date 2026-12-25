package cn.iocoder.yudao.module.ome.service.voice;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.ome.controller.app.voice.vo.AppOmeVoiceTextReqVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.home.OmeHomeDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.inventory.OmeInventoryBeliefDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.voice.OmeVoiceInteractionDO;
import cn.iocoder.yudao.module.ome.dal.mysql.voice.OmeVoiceInteractionMapper;
import cn.iocoder.yudao.module.ome.enums.OmeEventTopicConstants;
import cn.iocoder.yudao.module.ome.service.admin.OmeOpsSettingService;
import cn.iocoder.yudao.module.ome.service.decision.OmeDecisionService;
import cn.iocoder.yudao.module.ome.service.event.OmeDomainEventPublisher;
import cn.iocoder.yudao.module.ome.service.home.OmeHomeService;
import cn.iocoder.yudao.module.ome.service.inventory.OmeInventoryBeliefService;
import cn.iocoder.yudao.module.ome.service.ops.OmeQuotaService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.ome.enums.ErrorCodeConstants.HOME_NOT_EXISTS;

@Service
public class OmeVoiceServiceImpl implements OmeVoiceService {

    @Resource
    private OmeHomeService homeService;
    @Resource
    private OmeInventoryBeliefService inventoryBeliefService;
    @Resource
    private OmeDecisionService decisionService;
    @Resource
    private OmeVoiceInteractionMapper voiceInteractionMapper;
    @Resource
    private OmeDomainEventPublisher eventPublisher;
    @Resource
    private OmeOpsSettingService opsSettingService;
    @Resource
    private OmeQuotaService quotaService;

    @Override
    public OmeVoiceInteractionDO handleText(Long userId, AppOmeVoiceTextReqVO reqVO) {
        long start = System.currentTimeMillis();
        List<OmeHomeDO> homes = homeService.getHomeListByUserId(userId);
        OmeHomeDO home = reqVO.getHomeId() != null
                ? homes.stream().filter(item -> item.getId().equals(reqVO.getHomeId())).findFirst()
                .orElseThrow(() -> exception(HOME_NOT_EXISTS))
                : homes.stream().findFirst()
                .orElseThrow(() -> exception(HOME_NOT_EXISTS));
        homeService.validateHomeAccess(userId, home.getId());
        // 夜间静音：22:00 - 07:00 降低主动播报，只记录需求
        boolean nightQuietActive = opsSettingService.isNightQuietActive();
        // ASR 开放句配额：超限后降级为本地模板答案
        if (!quotaService.consume(home.getId(), "asr")) {
            OmeVoiceInteractionDO interaction = OmeVoiceInteractionDO.builder()
                    .deviceId(reqVO.getDeviceId())
                    .sessionId(reqVO.getSessionId())
                    .userId(userId)
                    .asrText(reqVO.getText())
                    .intent("degraded")
                    .toolsJson("[]")
                    .responseText(nightQuietActive ? "夜间静音中，已记录你的需求。" : "本月云端语音配额已用尽，已降级为本地模板答案。")
                    .result(nightQuietActive ? "broadcast" : "quota_degraded")
                    .latencyMs((int) (System.currentTimeMillis() - start))
                    .confirmed(false)
                    .build();
            voiceInteractionMapper.insert(interaction);
            eventPublisher.publish(OmeEventTopicConstants.VOICE_INTERACTION, null, Map.of(
                    "interactionId", interaction.getId(), "intent", interaction.getIntent()));
            return interaction;
        }
        String text = reqVO.getText();
        String intent;
        String tools;
        String response;
        if (StrUtil.containsAny(text, "还有", "剩", "有没有")) {
            intent = "query_inventory";
            tools = "query_inventory";
            List<OmeInventoryBeliefDO> inventory = inventoryBeliefService.getInventory(userId, home.getId(), null);
            response = inventory.isEmpty() ? "当前信念状态里还没有确认的食材，未覆盖区域需要补录。"
                    : "目前较有把握的有：" + inventory.stream().map(OmeInventoryBeliefDO::getName).collect(Collectors.joining("、"));
        } else if (StrUtil.contains(text, "想吃") || StrUtil.contains(text, "炒")) {
            intent = "dish_request";
            tools = "check_dish";
            String dish = text.contains("辣椒炒肉") ? "辣椒炒肉" : text.replace("今天想吃", "").replace("。", "");
            Map<String, Object> check = decisionService.checkDish(userId, home.getId(), dish);
            response = "按现有食材，已有" + check.get("present") + "，缺少" + check.get("missing") + "。要不要补进清单？";
        } else if (StrUtil.containsAny(text, "今晚吃什么", "吃什么")) {
            intent = "recommend_meal";
            tools = "recommend_meal";
            response = String.valueOf(decisionService.dailySuggestions(userId, home.getId()).get(0).get("title"));
        } else {
            intent = "unknown";
            tools = "";
            response = "我先记下了。你可以问家里还有什么，或者今天想吃什么。";
        }
        String finalResponse = nightQuietActive ? "夜间静音中，已记录你的需求。" : response;
        OmeVoiceInteractionDO interaction = OmeVoiceInteractionDO.builder()
                .deviceId(reqVO.getDeviceId())
                .sessionId(reqVO.getSessionId())
                .userId(userId)
                .asrText(text)
                .intent(intent)
                .toolsJson(JsonUtils.toJsonString(List.of(tools)))
                .responseText(finalResponse)
                .result(nightQuietActive ? "broadcast" : null)
                .latencyMs((int) (System.currentTimeMillis() - start))
                .confirmed(false)
                .build();
        voiceInteractionMapper.insert(interaction);
        eventPublisher.publish(OmeEventTopicConstants.VOICE_INTERACTION, null, Map.of(
                "interactionId", interaction.getId(), "intent", intent));
        return interaction;
    }
}

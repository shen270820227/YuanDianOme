package cn.iocoder.yudao.module.ome.service.clarify;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.ome.controller.app.clarify.vo.AppOmeClarificationAnswerReqVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.clarify.OmeClarificationDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.home.OmeHomeDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.inventory.OmeInventoryBeliefDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.observation.OmeObservationDO;
import cn.iocoder.yudao.module.ome.dal.mysql.clarify.OmeClarificationMapper;
import cn.iocoder.yudao.module.ome.enums.OmeEventTopicConstants;
import cn.iocoder.yudao.module.ome.framework.config.OmeProperties;
import cn.iocoder.yudao.module.ome.service.event.OmeDomainEventPublisher;
import cn.iocoder.yudao.module.ome.service.home.OmeHomeService;
import cn.iocoder.yudao.module.ome.service.inventory.OmeInventoryBeliefService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.ome.enums.ErrorCodeConstants.CLARIFICATION_ALREADY_ANSWERED;
import static cn.iocoder.yudao.module.ome.enums.ErrorCodeConstants.CLARIFICATION_NOT_EXISTS;

@Service
@Validated
public class OmeClarificationServiceImpl implements OmeClarificationService {

    @Resource
    private OmeClarificationMapper clarificationMapper;
    @Resource
    private OmeHomeService homeService;
    @Resource
    private OmeProperties omeProperties;
    @Resource
    private OmeInventoryBeliefService inventoryBeliefService;
    @Resource
    private OmeDomainEventPublisher eventPublisher;

    @Override
    public List<OmeClarificationDO> getPendingList(Long userId, Long homeId) {
        Long resolved = homeId != null ? homeId : homeService.getHomeListByUserId(userId).get(0).getId();
        homeService.validateHomeAccess(userId, resolved);
        return clarificationMapper.selectPendingByHomeId(resolved);
    }

    @Override
    public void maybeCreateFromObservation(OmeObservationDO observation, OmeInventoryBeliefDO belief) {
        int confidence = observation.getConfidence() == null ? 0 : observation.getConfidence();
        if (confidence >= omeProperties.getConfidence().getHigh()) {
            return;
        }
        Long pending = clarificationMapper.selectPendingCountBySessionId(observation.getSessionId());
        if (pending != null && pending >= omeProperties.getConfidence().getMaxClarifyPerSession()) {
            return;
        }
        String question = confidence >= omeProperties.getConfidence().getMid()
                ? "刚放进去的是" + observation.getName() + "，对吗？"
                : "有一件物品没看清，可以告诉我是什么吗？";
        OmeClarificationDO clarification = OmeClarificationDO.builder()
                .homeId(observation.getHomeId())
                .sessionId(observation.getSessionId())
                .beliefId(belief != null ? belief.getId() : null)
                .question(question)
                .optionsJson(JsonUtils.toJsonString(List.of("yes", "no", "unsure")))
                .channel("app")
                .status("pending")
                .build();
        clarificationMapper.insert(clarification);
        eventPublisher.publish(OmeEventTopicConstants.CLARIFICATION_REQUESTED, null, Map.of(
                "clarificationId", clarification.getId(),
                "homeId", clarification.getHomeId(),
                "channel", "app"
        ));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void answer(Long userId, Long id, AppOmeClarificationAnswerReqVO reqVO) {
        OmeClarificationDO clarification = clarificationMapper.selectById(id);
        if (clarification == null) {
            throw exception(CLARIFICATION_NOT_EXISTS);
        }
        homeService.validateHomeAccess(userId, clarification.getHomeId());
        if (!"pending".equals(clarification.getStatus())) {
            throw exception(CLARIFICATION_ALREADY_ANSWERED);
        }
        String answer = reqVO.getAnswer();
        boolean unsure = "unsure".equalsIgnoreCase(answer);
        boolean accepted = "yes".equalsIgnoreCase(answer) || "对".equals(answer);
        OmeClarificationDO update = new OmeClarificationDO();
        update.setId(id);
        update.setStatus(unsure ? "skipped" : "answered");
        update.setAnswerJson(JsonUtils.toJsonString(reqVO));
        update.setAnsweredAt(LocalDateTime.now());
        update.setAnsweredBy(userId);
        update.setChannel(StrUtil.blankToDefault(reqVO.getChannel(), clarification.getChannel()));
        clarificationMapper.updateById(update);
        if (!unsure && clarification.getBeliefId() != null) {
            inventoryBeliefService.confirmBelief(clarification.getBeliefId(), accepted);
        }
        eventPublisher.publish(OmeEventTopicConstants.CLARIFICATION_ANSWERED, null, Map.of(
                "clarificationId", id, "answer", answer));
    }
}

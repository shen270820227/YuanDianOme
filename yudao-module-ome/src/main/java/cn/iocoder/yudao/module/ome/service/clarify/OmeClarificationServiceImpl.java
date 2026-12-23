package cn.iocoder.yudao.module.ome.service.clarify;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.ome.controller.app.clarify.vo.AppOmeClarificationAnswerReqVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.clarify.OmeClarificationDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeDeviceDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.home.OmeHomeDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.inventory.OmeInventoryBeliefDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.observation.OmeObservationDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.session.OmeFridgeSessionDO;
import cn.iocoder.yudao.module.ome.dal.mysql.clarify.OmeClarificationMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.device.OmeDeviceMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.inventory.OmeInventoryBeliefMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.session.OmeFridgeSessionMapper;
import cn.iocoder.yudao.module.ome.enums.OmeEventTopicConstants;
import cn.iocoder.yudao.module.ome.framework.config.OmeProperties;
import cn.iocoder.yudao.module.ome.service.event.OmeDomainEventPublisher;
import cn.iocoder.yudao.module.ome.service.home.OmeHomeService;
import cn.iocoder.yudao.module.ome.service.inventory.OmeInventoryBeliefService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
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
    @Resource
    private OmeFridgeSessionMapper sessionMapper;
    @Resource
    private OmeInventoryBeliefMapper beliefMapper;
    @Resource
    private OmeDeviceMapper deviceMapper;

    @Override
    public List<OmeClarificationDO> getPendingList(Long userId, Long homeId) {
        Long resolved = homeId;
        if (resolved == null) {
            List<OmeHomeDO> homes = homeService.getHomeListByUserId(userId);
            if (homes.isEmpty()) {
                return Collections.emptyList();
            }
            resolved = homes.get(0).getId();
        }
        homeService.validateHomeAccess(userId, resolved);
        List<Long> sessionIds = sessionMapper.selectList(new LambdaQueryWrapper<OmeFridgeSessionDO>()
                        .eq(OmeFridgeSessionDO::getHomeId, resolved))
                .stream().map(OmeFridgeSessionDO::getId).toList();
        return clarificationMapper.selectPendingBySessionIds(sessionIds);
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
        Long homeId = resolveObservationHomeId(observation, belief);
        OmeClarificationDO clarification = OmeClarificationDO.builder()
                .deviceId(observation.getDeviceId())
                .sessionId(observation.getSessionId())
                .beliefId(belief != null ? belief.getId() : null)
                .question(question)
                .optionsJson(JsonUtils.toJsonString(List.of("yes", "no", "unsure")))
                .channel("app")
                .status("pending")
                .build();
        clarificationMapper.insert(clarification);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("clarificationId", clarification.getId());
        payload.put("homeId", homeId);
        payload.put("channel", "app");
        eventPublisher.publish(OmeEventTopicConstants.CLARIFICATION_REQUESTED, null, payload);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void answer(Long userId, Long id, AppOmeClarificationAnswerReqVO reqVO) {
        OmeClarificationDO clarification = clarificationMapper.selectById(id);
        if (clarification == null) {
            throw exception(CLARIFICATION_NOT_EXISTS);
        }
        Long homeId = resolveClarificationHomeId(clarification);
        if (homeId == null) {
            throw exception(CLARIFICATION_NOT_EXISTS);
        }
        homeService.validateHomeAccess(userId, homeId);
        if (!"pending".equals(clarification.getStatus())) {
            throw exception(CLARIFICATION_ALREADY_ANSWERED);
        }
        String answer = reqVO.getAnswer();
        boolean unsure = "unsure".equalsIgnoreCase(answer);
        boolean rejected = "no".equalsIgnoreCase(answer) || "不对".equals(answer);
        boolean named = !unsure && !rejected && !"yes".equalsIgnoreCase(answer) && !"对".equals(answer);
        boolean accepted = !unsure && !rejected;
        OmeClarificationDO update = new OmeClarificationDO();
        update.setId(id);
        update.setStatus(unsure ? "skipped" : "answered");
        update.setAnswerJson(JsonUtils.toJsonString(reqVO));
        update.setAnsweredAt(LocalDateTime.now());
        update.setAnsweredBy(userId);
        update.setChannel(StrUtil.blankToDefault(reqVO.getChannel(), clarification.getChannel()));
        clarificationMapper.updateById(update);
        if (!unsure && clarification.getBeliefId() != null) {
            inventoryBeliefService.confirmBelief(clarification.getBeliefId(), accepted, named ? answer : null);
        }
        eventPublisher.publish(OmeEventTopicConstants.CLARIFICATION_ANSWERED, null, Map.of(
                "clarificationId", id, "answer", answer));
    }

    /**
     * 待确认记录不再保存 home_id，按会话/信念/设备任一关联派生家庭上下文。
     */
    private Long resolveClarificationHomeId(OmeClarificationDO clarification) {
        if (clarification.getSessionId() != null) {
            OmeFridgeSessionDO session = sessionMapper.selectById(clarification.getSessionId());
            if (session != null && session.getHomeId() != null) {
                return session.getHomeId();
            }
        }
        if (clarification.getBeliefId() != null) {
            OmeInventoryBeliefDO belief = beliefMapper.selectById(clarification.getBeliefId());
            if (belief != null && belief.getHomeId() != null) {
                return belief.getHomeId();
            }
        }
        if (clarification.getDeviceId() != null) {
            OmeDeviceDO device = deviceMapper.selectById(clarification.getDeviceId());
            if (device != null) {
                return device.getHomeId();
            }
        }
        return null;
    }

    private Long resolveObservationHomeId(OmeObservationDO observation, OmeInventoryBeliefDO belief) {
        if (observation.getSessionId() != null) {
            OmeFridgeSessionDO session = sessionMapper.selectById(observation.getSessionId());
            if (session != null && session.getHomeId() != null) {
                return session.getHomeId();
            }
        }
        if (belief != null && belief.getHomeId() != null) {
            return belief.getHomeId();
        }
        if (observation.getDeviceId() != null) {
            OmeDeviceDO device = deviceMapper.selectById(observation.getDeviceId());
            if (device != null) {
                return device.getHomeId();
            }
        }
        return null;
    }
}

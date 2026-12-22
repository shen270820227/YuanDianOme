package cn.iocoder.yudao.module.ome.service.inventory;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.ome.controller.app.inventory.vo.AppOmeInventoryItemSaveReqVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.home.OmeHomeDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.inventory.OmeInventoryBeliefDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.observation.OmeObservationDO;
import cn.iocoder.yudao.module.ome.dal.mysql.inventory.OmeInventoryBeliefMapper;
import cn.iocoder.yudao.module.ome.enums.OmeEventTopicConstants;
import cn.iocoder.yudao.module.ome.framework.config.OmeProperties;
import cn.iocoder.yudao.module.ome.service.event.OmeDomainEventPublisher;
import cn.iocoder.yudao.module.ome.service.home.OmeHomeService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.ome.enums.ErrorCodeConstants.INVENTORY_NOT_EXISTS;

@Service
@Validated
public class OmeInventoryBeliefServiceImpl implements OmeInventoryBeliefService {

    @Resource
    private OmeInventoryBeliefMapper beliefMapper;
    @Resource
    private OmeHomeService homeService;
    @Resource
    private OmeProperties omeProperties;
    @Resource
    private OmeDomainEventPublisher eventPublisher;

    @Override
    public List<OmeInventoryBeliefDO> getInventory(Long userId, Long homeId, String filter) {
        Long resolvedHomeId = resolveHomeId(userId, homeId);
        homeService.validateHomeAccess(userId, resolvedHomeId);
        return beliefMapper.selectListByHomeId(resolvedHomeId, filter);
    }

    @Override
    public Long createManualItem(Long userId, AppOmeInventoryItemSaveReqVO reqVO) {
        homeService.validateHomeAccess(userId, reqVO.getHomeId());
        OmeInventoryBeliefDO belief = OmeInventoryBeliefDO.builder()
                .homeId(reqVO.getHomeId())
                .deviceId(reqVO.getDeviceId())
                .zone(StrUtil.blankToDefault(reqVO.getZone(), "cold_back"))
                .category(reqVO.getCategory())
                .name(reqVO.getName())
                .quantityMin(reqVO.getQuantityMin() != null ? reqVO.getQuantityMin() : BigDecimal.ONE)
                .quantityMax(reqVO.getQuantityMax() != null ? reqVO.getQuantityMax() : BigDecimal.ONE)
                .unit(StrUtil.blankToDefault(reqVO.getUnit(), "份"))
                .confidence(100)
                .addedAt(LocalDateTime.now())
                .lastSeenAt(LocalDateTime.now())
                .status("active")
                .source("user")
                .build();
        beliefMapper.insert(belief);
        eventPublisher.publish(OmeEventTopicConstants.BELIEF_UPDATED, null, Map.of(
                "beliefId", belief.getId(), "homeId", belief.getHomeId(), "source", "user"));
        return belief.getId();
    }

    @Override
    public OmeInventoryBeliefDO applyObservation(OmeObservationDO observation) {
        int confidence = observation.getConfidence() == null ? 0 : observation.getConfidence();
        int high = omeProperties.getConfidence().getHigh();
        int mid = omeProperties.getConfidence().getMid();
        String status;
        if (confidence >= high) {
            status = "active";
        } else if (confidence >= mid) {
            status = "pending_confirm";
        } else {
            status = "pending_confirm";
        }
        OmeInventoryBeliefDO exists = beliefMapper.selectActiveByHomeIdAndName(observation.getHomeId(), observation.getName());
        if (exists != null) {
            OmeInventoryBeliefDO update = new OmeInventoryBeliefDO();
            update.setId(exists.getId());
            update.setConfidence(confidence);
            update.setLastSeenSessionId(observation.getSessionId());
            update.setLastSeenAt(LocalDateTime.now());
            update.setStatus(status);
            update.setSource(observation.getType());
            beliefMapper.updateById(update);
            exists.setConfidence(confidence);
            exists.setStatus(status);
            eventPublisher.publish(OmeEventTopicConstants.BELIEF_UPDATED, null, Map.of(
                    "beliefId", exists.getId(), "homeId", exists.getHomeId(), "confidence", confidence));
            return exists;
        }
        OmeInventoryBeliefDO belief = OmeInventoryBeliefDO.builder()
                .homeId(observation.getHomeId())
                .deviceId(observation.getDeviceId())
                .zone(observation.getZone())
                .category(observation.getCategory())
                .name(observation.getName())
                .quantityMin(BigDecimal.ONE)
                .quantityMax(BigDecimal.ONE)
                .unit("份")
                .confidence(confidence)
                .addedAt(LocalDateTime.now())
                .lastSeenSessionId(observation.getSessionId())
                .lastSeenAt(LocalDateTime.now())
                .status(status)
                .source(observation.getType())
                .build();
        beliefMapper.insert(belief);
        eventPublisher.publish(OmeEventTopicConstants.BELIEF_UPDATED, null, Map.of(
                "beliefId", belief.getId(), "homeId", belief.getHomeId(), "confidence", confidence));
        return belief;
    }

    @Override
    public void confirmBelief(Long beliefId, boolean accepted) {
        OmeInventoryBeliefDO belief = beliefMapper.selectById(beliefId);
        if (belief == null) {
            throw exception(INVENTORY_NOT_EXISTS);
        }
        OmeInventoryBeliefDO update = new OmeInventoryBeliefDO();
        update.setId(beliefId);
        update.setStatus(accepted ? "active" : "removed");
        update.setConfidence(accepted ? Math.max(belief.getConfidence() == null ? 0 : belief.getConfidence(), 90) : belief.getConfidence());
        beliefMapper.updateById(update);
    }

    @Override
    public OmeInventoryBeliefDO validateBeliefAccess(Long userId, Long beliefId) {
        OmeInventoryBeliefDO belief = beliefMapper.selectById(beliefId);
        if (belief == null) {
            throw exception(INVENTORY_NOT_EXISTS);
        }
        homeService.validateHomeAccess(userId, belief.getHomeId());
        return belief;
    }

    private Long resolveHomeId(Long userId, Long homeId) {
        if (homeId != null) {
            return homeId;
        }
        List<OmeHomeDO> homes = homeService.getHomeListByUserId(userId);
        return homes.get(0).getId();
    }
}

package cn.iocoder.yudao.module.ome.controller.app.inventory;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.ome.controller.app.inventory.vo.AppOmeInventoryConfirmReqVO;
import cn.iocoder.yudao.module.ome.controller.app.inventory.vo.AppOmeInventoryItemSaveReqVO;
import cn.iocoder.yudao.module.ome.controller.app.inventory.vo.AppOmeInventoryItemUpdateReqVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.fridge.OmeFridgeModelDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.inventory.OmeInventoryBeliefDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.media.OmeMediaAssetDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.session.OmeFridgeSessionDO;
import cn.iocoder.yudao.module.ome.dal.mysql.fridge.OmeFridgeModelMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.media.OmeMediaAssetMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.session.OmeFridgeSessionMapper;
import cn.iocoder.yudao.module.ome.service.inventory.OmeInventoryBeliefService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 App - 库存信念")
@RestController
@RequestMapping("/ome")
@Validated
public class AppOmeInventoryController {

    @Resource
    private OmeInventoryBeliefService inventoryBeliefService;
    @Resource
    private OmeFridgeModelMapper fridgeModelMapper;
    @Resource
    private OmeMediaAssetMapper mediaAssetMapper;
    @Resource
    private OmeFridgeSessionMapper fridgeSessionMapper;

    @GetMapping("/inventory")
    @Operation(summary = "信念状态与临期/待确认列表")
    public CommonResult<List<OmeInventoryBeliefDO>> getInventory(@RequestParam(value = "homeId", required = false) Long homeId,
                                                                @RequestParam(value = "filter", required = false) String filter) {
        List<OmeInventoryBeliefDO> list = inventoryBeliefService.getInventory(getLoginUserId(), homeId, filter);
        fillImageUrls(list);
        return success(list);
    }

    /**
     * 为每个食材补充真实抓拍图地址：
     * 优先使用该食材最后观测会话的 keyframe；若没有，则回退到所属家庭最近一次上传的 keyframe，
     * 保证每个食材的详情页都能展示真实食材图片。
     */
    private void fillImageUrls(List<OmeInventoryBeliefDO> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        String backendBase = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        Map<Long, Long> homeFallbackFrame = new HashMap<>();
        for (OmeInventoryBeliefDO item : list) {
            OmeMediaAssetDO keyframe = mediaAssetMapper.selectUploadedKeyframeBySessionId(item.getLastSeenSessionId());
            if (keyframe == null && item.getHomeId() != null) {
                Long frameId = homeFallbackFrame.get(item.getHomeId());
                if (frameId == null) {
                    List<Long> sessionIds = fridgeSessionMapper.selectList(OmeFridgeSessionDO::getHomeId, item.getHomeId())
                            .stream().map(OmeFridgeSessionDO::getId).toList();
                    OmeMediaAssetDO fallback = mediaAssetMapper.selectLatestUploadedKeyframeBySessionIds(sessionIds);
                    frameId = fallback != null ? fallback.getId() : 0L;
                    homeFallbackFrame.put(item.getHomeId(), frameId);
                }
                if (frameId > 0) {
                    item.setImageUrl(backendBase + "/app-api/ome/media/keyframe/" + frameId);
                }
                continue;
            }
            if (keyframe != null) {
                item.setImageUrl(backendBase + "/app-api/ome/media/keyframe/" + keyframe.getId());
            }
        }
    }

    @PostMapping("/inventory/items")
    @Operation(summary = "手动补录未覆盖区域")
    public CommonResult<Long> createItem(@Valid @RequestBody AppOmeInventoryItemSaveReqVO reqVO) {
        return success(inventoryBeliefService.createManualItem(getLoginUserId(), reqVO));
    }

    @PutMapping("/inventory/items")
    @Operation(summary = "更新食材名称、分量或位置")
    public CommonResult<Boolean> updateItem(@Valid @RequestBody AppOmeInventoryItemUpdateReqVO reqVO) {
        inventoryBeliefService.updateItem(getLoginUserId(), reqVO);
        return success(true);
    }

    @PostMapping("/inventory/items/confirm")
    @Operation(summary = "确认待确认食材")
    public CommonResult<Boolean> confirmItem(@Valid @RequestBody AppOmeInventoryConfirmReqVO reqVO) {
        inventoryBeliefService.confirmItem(getLoginUserId(), reqVO);
        return success(true);
    }

    @DeleteMapping("/inventory/items")
    @Operation(summary = "移除食材")
    public CommonResult<Boolean> removeItem(@RequestParam("id") Long id) {
        inventoryBeliefService.removeItem(getLoginUserId(), id);
        return success(true);
    }

    @GetMapping("/fridge/model/list")
    @Operation(summary = "获得冰箱型号列表")
    public CommonResult<List<OmeFridgeModelDO>> getModelList() {
        return success(fridgeModelMapper.selectList());
    }
}

package cn.iocoder.yudao.module.ome.controller.app.inventory;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.ome.controller.app.inventory.vo.AppOmeInventoryItemSaveReqVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.fridge.OmeFridgeModelDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.inventory.OmeInventoryBeliefDO;
import cn.iocoder.yudao.module.ome.dal.mysql.fridge.OmeFridgeModelMapper;
import cn.iocoder.yudao.module.ome.service.inventory.OmeInventoryBeliefService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    @GetMapping("/inventory")
    @Operation(summary = "信念状态与临期/待确认列表")
    public CommonResult<List<OmeInventoryBeliefDO>> getInventory(@RequestParam(value = "homeId", required = false) Long homeId,
                                                                @RequestParam(value = "filter", required = false) String filter) {
        return success(inventoryBeliefService.getInventory(getLoginUserId(), homeId, filter));
    }

    @PostMapping("/inventory/items")
    @Operation(summary = "手动补录未覆盖区域")
    public CommonResult<Long> createItem(@Valid @RequestBody AppOmeInventoryItemSaveReqVO reqVO) {
        return success(inventoryBeliefService.createManualItem(getLoginUserId(), reqVO));
    }

    @GetMapping("/fridge/model/list")
    @Operation(summary = "获得冰箱型号列表")
    public CommonResult<List<OmeFridgeModelDO>> getModelList() {
        return success(fridgeModelMapper.selectList());
    }
}

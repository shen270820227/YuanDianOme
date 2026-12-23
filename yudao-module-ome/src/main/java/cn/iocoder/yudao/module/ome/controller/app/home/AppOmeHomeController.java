package cn.iocoder.yudao.module.ome.controller.app.home;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.ome.controller.admin.home.vo.OmeHomeRespVO;
import cn.iocoder.yudao.module.ome.controller.app.home.vo.AppOmeHomeSaveReqVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.home.OmeHomeDO;
import cn.iocoder.yudao.module.ome.service.device.OmeDeviceService;
import cn.iocoder.yudao.module.ome.service.home.OmeHomeService;
import cn.iocoder.yudao.module.ome.service.inventory.OmeInventoryBeliefService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 App - 家庭空间")
@RestController
@RequestMapping("/ome")
@Validated
public class AppOmeHomeController {

    @Resource
    private OmeHomeService homeService;
    @Resource
    private OmeDeviceService deviceService;
    @Resource
    private OmeInventoryBeliefService inventoryBeliefService;

    @GetMapping("/home/list")
    @Operation(summary = "获得当前用户的家庭列表")
    public CommonResult<List<OmeHomeRespVO>> getHomeList() {
        return success(BeanUtils.toBean(homeService.getHomeListByUserId(getLoginUserId()), OmeHomeRespVO.class));
    }

    @PostMapping("/home/create")
    @Operation(summary = "新建家庭空间")
    public CommonResult<Long> createHome(@Valid @RequestBody AppOmeHomeSaveReqVO reqVO) {
        return success(homeService.createHome(getLoginUserId(), reqVO.getName()).getId());
    }

    @GetMapping("/families/{id}/overview")
    @Operation(summary = "家庭食材与设备总览（含未覆盖区域说明）")
    public CommonResult<Map<String, Object>> getFamilyOverview(@PathVariable("id") Long id) {
        Long userId = getLoginUserId();
        homeService.validateHomeAccess(userId, id);
        OmeHomeDO home = homeService.getHomeListByUserId(userId).stream()
                .filter(item -> item.getId().equals(id)).findFirst().orElse(null);
        Map<String, Object> overview = new LinkedHashMap<>();
        overview.put("family", home);
        overview.put("devices", deviceService.getDeviceListByUserId(userId).stream()
                .filter(device -> id.equals(device.getHomeId())).toList());
        overview.put("inventory", inventoryBeliefService.getInventory(userId, id, null));
        overview.put("uncoveredZones", List.of("cold_back", "freezer"));
        overview.put("coverageNote", "只覆盖冷藏区门口与前区，不承诺全箱逐件盘点");
        return success(overview);
    }

}

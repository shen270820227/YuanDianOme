package cn.iocoder.yudao.module.ome.controller.app.subscription;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.ome.dal.dataobject.home.OmeHomeDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.ops.OmeCloudQuotaDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.subscription.OmeSubscriptionDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.subscription.OmeSubscriptionItemDO;
import cn.iocoder.yudao.module.ome.service.home.OmeHomeService;
import cn.iocoder.yudao.module.ome.service.ops.OmeQuotaService;
import cn.iocoder.yudao.module.ome.service.subscription.OmeSubscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 App - 订阅")
@RestController
@RequestMapping("/ome/subscription")
@Validated
public class AppOmeSubscriptionController {

    @Resource
    private OmeSubscriptionService subscriptionService;
    @Resource
    private OmeQuotaService quotaService;
    @Resource
    private OmeHomeService homeService;

    @GetMapping("/current")
    @Operation(summary = "获得当前订阅（按设备归属，账号添加该设备即可使用）")
    public CommonResult<OmeSubscriptionDO> getCurrent() {
        return success(subscriptionService.getCurrentSubscription(getLoginUserId()));
    }

    @GetMapping("/list")
    @Operation(summary = "获得当前账号可用的订阅列表")
    public CommonResult<List<OmeSubscriptionDO>> getList() {
        return success(subscriptionService.getAccessibleSubscriptions(getLoginUserId()));
    }

    @GetMapping("/items")
    @Operation(summary = "获得当前订阅项目明细")
    public CommonResult<List<OmeSubscriptionItemDO>> getItems() {
        OmeSubscriptionDO current = subscriptionService.getCurrentSubscription(getLoginUserId());
        return success(subscriptionService.getSubscriptionItems(current));
    }

    @GetMapping("/device-features")
    @Operation(summary = "获得指定设备对当前账号生效的订阅项目")
    public CommonResult<List<OmeSubscriptionItemDO>> getDeviceFeatures(
            @Parameter(description = "设备编号") @RequestParam("deviceId") Long deviceId) {
        return success(subscriptionService.getDeviceSubscriptionItems(getLoginUserId(), deviceId));
    }

    @GetMapping("/quota")
    @Operation(summary = "获得当前家庭云配额")
    public CommonResult<OmeCloudQuotaDO> getQuota() {
        Long userId = getLoginUserId();
        List<OmeHomeDO> homes = homeService.getHomeListByUserId(userId);
        if (homes.isEmpty()) {
            return success(null);
        }
        Long homeId = homes.get(0).getId();
        homeService.validateHomeAccess(userId, homeId);
        return success(quotaService.getOrCreateCurrentQuota(homeId));
    }

    @GetMapping
    @Operation(summary = "架构接口：查询订阅")
    public CommonResult<OmeSubscriptionDO> getSubscription() {
        return success(subscriptionService.getCurrentSubscription(getLoginUserId()));
    }

    @PostMapping("/order")
    @Operation(summary = "订阅下单骨架，后续接支付模块")
    public CommonResult<OmeSubscriptionDO> order() {
        return success(subscriptionService.getCurrentSubscription(getLoginUserId()));
    }

}

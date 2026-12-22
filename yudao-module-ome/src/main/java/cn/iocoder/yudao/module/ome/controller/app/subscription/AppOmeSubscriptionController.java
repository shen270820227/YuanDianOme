package cn.iocoder.yudao.module.ome.controller.app.subscription;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.ome.dal.dataobject.subscription.OmeSubscriptionDO;
import cn.iocoder.yudao.module.ome.service.subscription.OmeSubscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 App - 订阅")
@RestController
@RequestMapping("/ome/subscription")
@Validated
public class AppOmeSubscriptionController {

    @Resource
    private OmeSubscriptionService subscriptionService;

    @GetMapping("/current")
    @Operation(summary = "获得当前订阅")
    public CommonResult<OmeSubscriptionDO> getCurrent() {
        return success(subscriptionService.getCurrentSubscription(getLoginUserId()));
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

package cn.iocoder.yudao.module.ome.controller.app.order;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.ome.controller.admin.order.vo.OmeOrderRespVO;
import cn.iocoder.yudao.module.ome.service.order.OmeOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 App - 订单")
@RestController
@RequestMapping("/ome/order")
@Validated
public class AppOmeOrderController {

    @Resource
    private OmeOrderService orderService;

    @GetMapping("/list")
    @Operation(summary = "获得订单列表")
    public CommonResult<List<OmeOrderRespVO>> getOrderList() {
        return success(BeanUtils.toBean(orderService.getOrderList(getLoginUserId()), OmeOrderRespVO.class));
    }

    @GetMapping("/get")
    @Operation(summary = "获得订单详情")
    @Parameter(name = "id", description = "编号", required = true)
    public CommonResult<OmeOrderRespVO> getOrder(@RequestParam("id") Long id) {
        return success(BeanUtils.toBean(orderService.getOrder(getLoginUserId(), id), OmeOrderRespVO.class));
    }

    @PostMapping
    @Operation(summary = "采购适配层下单/比价跳转骨架，第三方不可用时降级为清单")
    public CommonResult<Map<String, Object>> createOrder(@RequestBody Map<String, Object> body) {
        return success(Map.of(
                "status", "degraded",
                "message", "采购渠道尚未接入，已保留订单入口，可先使用购物清单",
                "payload", body
        ));
    }

}

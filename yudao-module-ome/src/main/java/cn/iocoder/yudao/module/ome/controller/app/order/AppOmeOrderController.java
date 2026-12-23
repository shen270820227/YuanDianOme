package cn.iocoder.yudao.module.ome.controller.app.order;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.ome.controller.app.order.vo.AppOmeOrderItemRespVO;
import cn.iocoder.yudao.module.ome.controller.app.order.vo.AppOmeOrderRespVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.order.OmeOrderDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.order.OmeOrderItemDO;
import cn.iocoder.yudao.module.ome.dal.mysql.order.OmeOrderItemMapper;
import cn.iocoder.yudao.module.ome.service.order.OmeOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 App - 订单")
@RestController
@RequestMapping("/ome/order")
@Validated
public class AppOmeOrderController {

    @Resource
    private OmeOrderService orderService;
    @Resource
    private OmeOrderItemMapper orderItemMapper;

    @GetMapping("/list")
    @Operation(summary = "获得订单列表")
    public CommonResult<List<AppOmeOrderRespVO>> getOrderList() {
        return success(buildOrders(orderService.getOrderList(getLoginUserId())));
    }

    @GetMapping("/get")
    @Operation(summary = "获得订单详情")
    @Parameter(name = "id", description = "编号", required = true)
    public CommonResult<AppOmeOrderRespVO> getOrder(@RequestParam("id") Long id) {
        return success(buildOrders(List.of(orderService.getOrder(getLoginUserId(), id))).get(0));
    }

    @PutMapping("/pay")
    @Operation(summary = "支付订单")
    public CommonResult<Boolean> pay(@RequestParam("id") Long id) {
        orderService.updateStatus(getLoginUserId(), id, "shipping");
        return success(true);
    }

    @PutMapping("/cancel")
    @Operation(summary = "取消订单")
    public CommonResult<Boolean> cancel(@RequestParam("id") Long id) {
        orderService.updateStatus(getLoginUserId(), id, "cancelled");
        return success(true);
    }

    @PutMapping("/confirm")
    @Operation(summary = "确认收货")
    public CommonResult<Boolean> confirm(@RequestParam("id") Long id) {
        orderService.updateStatus(getLoginUserId(), id, "done");
        return success(true);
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

    private List<AppOmeOrderRespVO> buildOrders(List<OmeOrderDO> orders) {
        if (CollUtil.isEmpty(orders)) {
            return Collections.emptyList();
        }
        List<OmeOrderItemDO> items = orderItemMapper.selectListByOrderIds(convertList(orders, OmeOrderDO::getId));
        Map<Long, List<OmeOrderItemDO>> itemMap = items.stream().collect(Collectors.groupingBy(OmeOrderItemDO::getOrderId));
        return orders.stream().map(order -> {
            AppOmeOrderRespVO vo = BeanUtils.toBean(order, AppOmeOrderRespVO.class);
            List<OmeOrderItemDO> orderItems = itemMap.getOrDefault(order.getId(), Collections.emptyList());
            vo.setItems(BeanUtils.toBean(orderItems, AppOmeOrderItemRespVO.class));
            // 商品摘要由订单项动态拼接，不落冗余文本列
            vo.setItemsText(orderItems.stream().map(OmeOrderItemDO::getName)
                    .filter(java.util.Objects::nonNull).collect(Collectors.joining("、")));
            return vo;
        }).toList();
    }

}

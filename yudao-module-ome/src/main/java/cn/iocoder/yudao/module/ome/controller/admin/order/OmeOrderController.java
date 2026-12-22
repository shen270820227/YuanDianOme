package cn.iocoder.yudao.module.ome.controller.admin.order;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.ome.controller.admin.order.vo.OmeOrderPageReqVO;
import cn.iocoder.yudao.module.ome.controller.admin.order.vo.OmeOrderRespVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.order.OmeOrderDO;
import cn.iocoder.yudao.module.ome.service.order.OmeOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 订单")
@RestController
@RequestMapping("/ome/order")
@Validated
public class OmeOrderController {

    @Resource
    private OmeOrderService orderService;

    @GetMapping("/page")
    @Operation(summary = "获得订单分页")
    @PreAuthorize("@ss.hasPermission('ome:order:query')")
    public CommonResult<PageResult<OmeOrderRespVO>> getOrderPage(@Valid OmeOrderPageReqVO reqVO) {
        PageResult<OmeOrderDO> pageResult = orderService.getOrderPage(reqVO);
        return success(BeanUtils.toBean(pageResult, OmeOrderRespVO.class));
    }

}

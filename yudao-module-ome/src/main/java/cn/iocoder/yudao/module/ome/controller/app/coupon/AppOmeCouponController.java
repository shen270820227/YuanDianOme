package cn.iocoder.yudao.module.ome.controller.app.coupon;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.ome.dal.dataobject.order.OmeCouponDO;
import cn.iocoder.yudao.module.ome.dal.mysql.order.OmeCouponMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 App - 优惠券")
@RestController
@RequestMapping("/ome/coupon")
@Validated
public class AppOmeCouponController {

    @Resource
    private OmeCouponMapper couponMapper;

    @GetMapping("/list")
    @Operation(summary = "获得当前用户优惠券")
    public CommonResult<List<OmeCouponDO>> getCouponList() {
        return success(couponMapper.selectListByUserId(getLoginUserId()));
    }
}

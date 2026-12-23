package cn.iocoder.yudao.module.ome.controller.app.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "用户 App - 订单商品")
@Data
public class AppOmeOrderItemRespVO {

    private Long id;
    private String name;
    private String spec;
    private Integer qty;
    private BigDecimal price;
    private String icon;
}

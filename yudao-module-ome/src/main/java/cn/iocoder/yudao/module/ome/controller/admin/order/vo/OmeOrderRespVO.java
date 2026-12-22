package cn.iocoder.yudao.module.ome.controller.admin.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 订单 Response VO")
@Data
public class OmeOrderRespVO {

    private Long id;
    private Long userId;
    private String orderNo;
    private String platform;
    private String status;
    private BigDecimal freight;
    private Long addressId;
    private LocalDateTime createTime;

}

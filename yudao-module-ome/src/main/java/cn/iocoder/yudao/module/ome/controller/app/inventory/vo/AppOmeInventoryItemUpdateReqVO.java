package cn.iocoder.yudao.module.ome.controller.app.inventory.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "用户 App - 更新库存信念")
@Data
public class AppOmeInventoryItemUpdateReqVO {

    @NotNull(message = "库存编号不能为空")
    private Long id;

    private String name;
    private String zone;
    private String category;
    private BigDecimal quantityMin;
    private BigDecimal quantityMax;
    private String unit;
    /** active / pending_confirm / consumed / removed */
    private String status;
}

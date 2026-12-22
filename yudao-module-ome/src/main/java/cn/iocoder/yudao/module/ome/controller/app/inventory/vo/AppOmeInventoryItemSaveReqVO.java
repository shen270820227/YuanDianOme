package cn.iocoder.yudao.module.ome.controller.app.inventory.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "用户 App - 手动补录库存信念")
@Data
public class AppOmeInventoryItemSaveReqVO {

    @NotNull(message = "家庭编号不能为空")
    private Long homeId;

    private Long deviceId;

    @Schema(description = "区域，未覆盖区域可填 cold_back")
    private String zone;

    @NotEmpty(message = "食材名称不能为空")
    private String name;

    private String category;
    private BigDecimal quantityMin;
    private BigDecimal quantityMax;
    private String unit;
}

package cn.iocoder.yudao.module.ome.controller.app.inventory.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "用户 App - 确认待确认食材")
@Data
public class AppOmeInventoryConfirmReqVO {

    @NotNull(message = "库存编号不能为空")
    private Long id;

    @Schema(description = "确认后的食材名称")
    private String name;
}

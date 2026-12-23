package cn.iocoder.yudao.module.ome.controller.app.device.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Schema(description = "用户 App - 添加设备 Request VO")
@Data
public class AppOmeDeviceSaveReqVO {

    @Schema(description = "设备名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "元点 Ome")
    @NotEmpty(message = "设备名称不能为空")
    private String name;

    @Schema(description = "家庭名称", example = "我家")
    private String homeName;

    @Schema(description = "是否冰箱", example = "true")
    private Boolean fridge;

    @Schema(description = "摆放位置", example = "厨房")
    private String room;

    @Schema(description = "冰箱型号编号")
    private Long modelId;

}

package cn.iocoder.yudao.module.ome.controller.admin.ops.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Schema(description = "管理后台 - 运营设置开关")
@Data
public class OmeAdminSettingSaveReqVO {

    @Schema(description = "设置键", requiredMode = Schema.RequiredMode.REQUIRED, example = "doorAlert")
    @NotBlank(message = "设置键不能为空")
    private String key;

    @Schema(description = "是否开启")
    private Boolean enabled;
}

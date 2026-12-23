package cn.iocoder.yudao.module.ome.controller.app.home.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Schema(description = "用户 App - 家庭空间保存 Request VO")
@Data
public class AppOmeHomeSaveReqVO {

    @Schema(description = "家庭名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "父母家")
    @NotEmpty(message = "家庭名称不能为空")
    @Size(max = 32, message = "家庭名称不能超过 32 个字符")
    private String name;

}

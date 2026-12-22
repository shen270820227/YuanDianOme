package cn.iocoder.yudao.module.ome.controller.app.clarify.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Schema(description = "用户 App - 回答澄清")
@Data
public class AppOmeClarificationAnswerReqVO {

    @Schema(description = "yes / no / unsure / 具体名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "回答不能为空")
    private String answer;

    @Schema(description = "渠道：app / voice")
    private String channel;
}

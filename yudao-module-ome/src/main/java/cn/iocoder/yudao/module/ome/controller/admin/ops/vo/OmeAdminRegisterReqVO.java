package cn.iocoder.yudao.module.ome.controller.admin.ops.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Schema(description = "管理后台 - 运营账号注册")
@Data
public class OmeAdminRegisterReqVO {

    @NotBlank(message = "姓名不能为空")
    private String name;

    @NotBlank(message = "手机号不能为空")
    private String phone;

    @NotBlank(message = "账号不能为空")
    private String username;

    @Schema(description = "申请角色：运营 / 客服 / 设备运维")
    private String role;

    @NotBlank(message = "密码不能为空")
    @Length(min = 6, max = 16, message = "密码长度为 6-16 位")
    private String password;
}

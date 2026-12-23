package cn.iocoder.yudao.module.ome.controller.admin.ops.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Set;

@Schema(description = "管理后台 - 运营角色创建/更新 Request VO")
@Data
public class OmeAdminRoleSaveReqVO {

    @Schema(description = "角色名称")
    @NotBlank(message = "角色名称不能为空")
    @Size(max = 30, message = "角色名称长度不能超过 30 个字符")
    private String name;

    @Schema(description = "角色编码")
    @NotBlank(message = "角色编码不能为空")
    @Size(max = 64, message = "角色编码长度不能超过 64 个字符")
    @Pattern(regexp = "^[a-zA-Z][a-zA-Z0-9_:-]{1,63}$", message = "角色编码由字母、数字、下划线组成，且以字母开头")
    private String code;

    @Schema(description = "显示顺序，默认 10")
    @Min(value = 0, message = "显示顺序不能小于 0")
    private Integer sort;

    @Schema(description = "状态：0 启用 / 1 停用，默认 0")
    @Min(value = 0, message = "状态值不正确")
    @Max(value = 1, message = "状态值不正确")
    private Integer status;

    @Schema(description = "备注")
    @Size(max = 500, message = "备注长度不能超过 500 个字符")
    private String remark;

    @Schema(description = "拥有的运营后台菜单编号集合")
    private Set<Long> menuIds;

}

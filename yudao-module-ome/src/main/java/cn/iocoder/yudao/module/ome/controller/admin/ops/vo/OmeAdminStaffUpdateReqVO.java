package cn.iocoder.yudao.module.ome.controller.admin.ops.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Set;

@Schema(description = "管理后台 - 运营账号更新 Request VO")
@Data
public class OmeAdminStaffUpdateReqVO {

    @Schema(description = "姓名 / 昵称")
    @Size(max = 30, message = "姓名长度不能超过 30 个字符")
    private String nickname;

    @Schema(description = "手机号")
    @Size(max = 11, message = "手机号长度不能超过 11 个字符")
    private String mobile;

    @Schema(description = "状态：0 启用 / 1 停用")
    @Min(value = 0, message = "状态值不正确")
    @Max(value = 1, message = "状态值不正确")
    private Integer status;

    @Schema(description = "备注")
    @Size(max = 255, message = "备注长度不能超过 255 个字符")
    private String remark;

    @Schema(description = "角色编号集合")
    private Set<Long> roleIds;

}

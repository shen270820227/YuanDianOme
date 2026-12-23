package cn.iocoder.yudao.module.ome.controller.admin.ops.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Schema(description = "管理后台 - 运营台修改设备 Request VO")
@Data
public class OmeAdminDeviceUpdateReqVO {

    @Schema(description = "设备名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "元点 Ome")
    @NotBlank(message = "设备名称不能为空")
    @Size(max = 64, message = "设备名称长度不能超过 64 个字符")
    private String name;

    @Schema(description = "设备序列号", example = "OME-2026-0001")
    @Size(max = 64, message = "设备序列号长度不能超过 64 个字符")
    private String sn;

    @Schema(description = "设备类型", example = "ome")
    @Size(max = 32, message = "设备类型长度不能超过 32 个字符")
    private String kind;

    @Schema(description = "摆放位置", example = "厨房")
    @Size(max = 32, message = "摆放位置长度不能超过 32 个字符")
    private String room;

    @Schema(description = "固件版本", example = "1.2.4")
    @Size(max = 32, message = "固件版本长度不能超过 32 个字符")
    private String firmware;

    @Schema(description = "设备状态：bound / unbound / revoked", example = "bound")
    @Pattern(regexp = "bound|unbound|revoked", message = "设备状态只能是 bound / unbound / revoked")
    private String status;

}

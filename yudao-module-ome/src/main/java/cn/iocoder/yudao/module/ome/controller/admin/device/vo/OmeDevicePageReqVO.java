package cn.iocoder.yudao.module.ome.controller.admin.device.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 设备分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class OmeDevicePageReqVO extends PageParam {

    @Schema(description = "设备名称")
    private String name;

    @Schema(description = "家庭编号")
    private Long homeId;

    @Schema(description = "设备类型")
    private String kind;

}

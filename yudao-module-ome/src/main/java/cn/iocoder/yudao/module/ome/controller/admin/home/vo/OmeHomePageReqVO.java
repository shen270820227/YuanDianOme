package cn.iocoder.yudao.module.ome.controller.admin.home.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 家庭空间分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class OmeHomePageReqVO extends PageParam {

    @Schema(description = "家庭名称")
    private String name;

    @Schema(description = "户主会员编号")
    private Long ownerUserId;

}

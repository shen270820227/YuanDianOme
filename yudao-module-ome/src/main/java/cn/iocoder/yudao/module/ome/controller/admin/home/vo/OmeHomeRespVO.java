package cn.iocoder.yudao.module.ome.controller.admin.home.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 家庭空间 Response VO")
@Data
public class OmeHomeRespVO {

    private Long id;
    private String name;
    private Long ownerUserId;
    private String city;
    private LocalDateTime createTime;

}

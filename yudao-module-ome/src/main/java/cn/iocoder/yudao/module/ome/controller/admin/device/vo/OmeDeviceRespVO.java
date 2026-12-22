package cn.iocoder.yudao.module.ome.controller.admin.device.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 设备 Response VO")
@Data
public class OmeDeviceRespVO {

    private Long id;
    private Long homeId;
    private String name;
    private String kind;
    private String deviceType;
    private Long modelId;
    private String room;
    private Boolean online;
    private Boolean homeDisplay;
    private String sn;
    private String firmware;
    private String status;
    private LocalDateTime createTime;

}

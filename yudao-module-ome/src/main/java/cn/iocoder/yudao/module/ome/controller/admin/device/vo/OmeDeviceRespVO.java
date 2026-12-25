package cn.iocoder.yudao.module.ome.controller.admin.device.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 设备 Response VO")
@Data
public class OmeDeviceRespVO {

    private Long id;
    private Long homeId;
    private Long userId;
    private String name;
    private String kind;
    private String deviceType;
    private Long modelId;
    private String room;
    private String wifiSsid;
    private String provisionStatus;
    private Boolean online;
    private Boolean homeDisplay;
    private String sn;
    private String firmware;
    private String city;
    private String wifi;
    private String lens;
    private String powerLabel;
    private String doorLabel;
    private String fridgeName;
    private LocalDateTime lastEventAt;
    private String status;
    private LocalDateTime createTime;

}

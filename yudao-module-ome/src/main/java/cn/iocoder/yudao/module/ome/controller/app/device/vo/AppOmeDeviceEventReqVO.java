package cn.iocoder.yudao.module.ome.controller.app.device.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "设备接入 - MQTT 归一化事件")
@Data
public class AppOmeDeviceEventReqVO {

    @Schema(description = "幂等事件号")
    private String eventId;

    @Schema(description = "设备编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "设备编号不能为空")
    private Long deviceId;

    @Schema(description = "事件类型：door_opened / door_closed / heartbeat / power / last_gasp", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "事件类型不能为空")
    private String type;

    @Schema(description = "会话号，设备侧可预生成")
    private String sessionNo;

    @Schema(description = "区域：cold_front / cold_back / freezer")
    private String zone;

    @Schema(description = "设备端时间，仅诊断")
    private String deviceTime;

    @Schema(description = "TOF 距离厘米")
    private Integer tofCm;

    @Schema(description = "供电：wall_usb / battery")
    private String power;

    @Schema(description = "电量")
    private Integer battery;

    @Schema(description = "固件版本")
    private String firmware;

    @Schema(description = "信号强度")
    private Integer signal;
}

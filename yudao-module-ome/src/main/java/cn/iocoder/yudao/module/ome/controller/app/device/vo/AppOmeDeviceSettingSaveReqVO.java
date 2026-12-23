package cn.iocoder.yudao.module.ome.controller.app.device.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "用户 App - 设备功能设置")
@Data
public class AppOmeDeviceSettingSaveReqVO {

    @NotNull(message = "设备编号不能为空")
    private Long deviceId;

    private String broadcast;
    private Boolean nightMute;
    private Boolean alertDoor;
    private Boolean alertPower;
    private Boolean alertAbnormal;
    private Boolean imageConsent;
    private Boolean voiceConsent;
    private Boolean roommateAck;
}

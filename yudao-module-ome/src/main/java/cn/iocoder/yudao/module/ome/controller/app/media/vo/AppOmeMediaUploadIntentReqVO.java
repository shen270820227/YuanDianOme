package cn.iocoder.yudao.module.ome.controller.app.media.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "设备 - 媒体上传意图")
@Data
public class AppOmeMediaUploadIntentReqVO {

    @NotNull(message = "设备编号不能为空")
    private Long deviceId;

    @Schema(description = "会话号")
    @NotEmpty(message = "会话号不能为空")
    private String sessionNo;

    @Schema(description = "event_clip / keyframe / package_photo")
    @NotEmpty(message = "媒体类型不能为空")
    private String mediaType;

    private String mime;
    private Integer durationMs;
    private Long size;
    @NotEmpty(message = "校验和不能为空")
    private String checksum;
    private String filename;
}

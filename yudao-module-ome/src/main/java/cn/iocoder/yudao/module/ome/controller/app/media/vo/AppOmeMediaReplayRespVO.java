package cn.iocoder.yudao.module.ome.controller.app.media.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "用户 App - 回看媒体")
@Data
public class AppOmeMediaReplayRespVO {

    private Long id;
    private Long sessionId;
    private Long deviceId;
    private String mediaType;
    private String ossKey;
    private String mime;
    private Integer durationMs;
    private Long size;
    private String status;
    private LocalDateTime createTime;
    private String originalName;
    private String playUrl;
}

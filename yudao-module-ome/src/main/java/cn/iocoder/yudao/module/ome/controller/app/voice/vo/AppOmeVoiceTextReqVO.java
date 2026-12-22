package cn.iocoder.yudao.module.ome.controller.app.voice.vo;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class AppOmeVoiceTextReqVO {

    private Long homeId;
    private Long deviceId;
    private Long sessionId;

    @NotEmpty(message = "文本不能为空")
    private String text;
}

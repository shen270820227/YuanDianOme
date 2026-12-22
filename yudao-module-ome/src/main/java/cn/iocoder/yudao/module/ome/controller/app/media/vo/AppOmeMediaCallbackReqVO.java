package cn.iocoder.yudao.module.ome.controller.app.media.vo;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AppOmeMediaCallbackReqVO {

    @NotNull(message = "设备编号不能为空")
    private Long deviceId;

    @NotEmpty(message = "会话号不能为空")
    private String sessionNo;

    @NotEmpty(message = "校验和不能为空")
    private String checksum;
}

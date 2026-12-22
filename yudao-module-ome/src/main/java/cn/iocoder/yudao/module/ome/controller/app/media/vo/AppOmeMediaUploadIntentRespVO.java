package cn.iocoder.yudao.module.ome.controller.app.media.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "设备 - 预签名上传结果")
@Data
public class AppOmeMediaUploadIntentRespVO {

    private Long assetId;
    private String ossKey;
    private String uploadUrl;
    private String visitUrl;
    private Integer expireSeconds;
}

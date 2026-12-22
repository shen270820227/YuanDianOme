package cn.iocoder.yudao.module.ome.controller.app.device.vo;

import lombok.Data;

@Data
public class AppOmeInstallCheckReqVO {

    private Boolean cameraOk;
    private Boolean tofOk;
    private Boolean micOk;
    private Boolean speakerOk;
    private Boolean networkOk;
}

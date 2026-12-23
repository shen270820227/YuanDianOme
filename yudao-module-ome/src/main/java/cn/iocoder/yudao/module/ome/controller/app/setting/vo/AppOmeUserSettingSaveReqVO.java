package cn.iocoder.yudao.module.ome.controller.app.setting.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "用户 App - 用户应用设置更新")
@Data
public class AppOmeUserSettingSaveReqVO {

    private Boolean notifyDevice;
    private Boolean notifyOrder;
    private Boolean notifySystem;
    private Boolean wechatPush;
    private String videoAutoplay;
    private Boolean buttonSound;
    private Boolean buttonVibrate;
    private Boolean autoDiscover;
    private Boolean familyRecommend;
    private String launchPage;
    private String region;
    private String language;
    private Boolean orderNoticeHidden;

}

package cn.iocoder.yudao.module.ome.dal.dataobject.setting;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("ome_user_setting")
@KeySequence("ome_user_setting_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmeUserSettingDO extends TenantBaseDO {

    @TableId
    private Long id;
    private Long userId;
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

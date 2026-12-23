package cn.iocoder.yudao.module.ome.dal.dataobject.device;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("ome_device_setting")
@KeySequence("ome_device_setting_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmeDeviceSettingDO extends TenantBaseDO {

    @TableId
    private Long id;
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

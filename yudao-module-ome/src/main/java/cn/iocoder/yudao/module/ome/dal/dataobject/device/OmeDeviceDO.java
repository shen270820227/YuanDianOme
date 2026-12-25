package cn.iocoder.yudao.module.ome.dal.dataobject.device;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("ome_device")
@KeySequence("ome_device_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmeDeviceDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 所属家庭编号；解绑后置空 */
    private Long homeId;
    /** 所属账号编号（绑定账号）；解绑后置空 */
    private Long userId;
    private String name;
    /** ome / fridge / camera / cabinet */
    private String kind;
    /** fridge_module / cabinet */
    private String deviceType;
    private Long modelId;
    private String room;
    /** 配网接入的家庭 WiFi 名称 */
    private String wifiSsid;
    /** 配网状态：unprovisioned / provisioned */
    private String provisionStatus;
    private Boolean online;
    private Boolean homeDisplay;
    private String sn;
    private String firmware;
    private String certFingerprint;
    private java.time.LocalDateTime boundAt;
    /** 解绑时间；解绑后 homeId 置空 */
    private java.time.LocalDateTime unbindAt;
    /** bound / unbound / revoked */
    private String status;

}

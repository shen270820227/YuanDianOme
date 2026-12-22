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
    private Long homeId;
    private String name;
    /** ome / fridge / camera / cabinet */
    private String kind;
    /** fridge_module / cabinet */
    private String deviceType;
    private Long modelId;
    private String room;
    private Boolean online;
    private Boolean homeDisplay;
    private String sn;
    private String firmware;
    private String city;
    private String wifi;
    private String lens;
    private String powerLabel;
    private String doorLabel;
    private String fridgeName;
    private java.time.LocalDateTime lastEventAt;
    private String certFingerprint;
    private java.time.LocalDateTime boundAt;
    /** bound / unbound / revoked */
    private String status;

}

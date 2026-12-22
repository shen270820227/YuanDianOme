package cn.iocoder.yudao.module.ome.dal.dataobject.device;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

@TableName("ome_device_shadow")
@KeySequence("ome_device_shadow_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmeDeviceShadowDO extends TenantBaseDO {

    @TableId
    private Long id;
    private Long deviceId;
    private Boolean online;
    /** open / closed / unknown */
    private String doorState;
    /** pending / ok / fail */
    private String installStatus;
    /** wall_usb / battery */
    private String powerSource;
    private Integer battery;
    private LocalDateTime lastHeartbeatAt;
    private Long lastSessionId;
    private String desiredJson;
    private String reportedJson;
    private Integer version;
    private Integer tofCm;
    private Integer storagePct;
    private String cameraStatus;
    private String micStatus;
    private String speakerStatus;
    private String installLabel;
}

package cn.iocoder.yudao.module.ome.dal.dataobject.device;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 终端设备释放记录：只有明确解绑/管理员删除或改 SN/置 unbound/revoked 才写入。
 * 心跳遇到“设备不存在”时，只有命中本表才让板端清 WiFi 回 AP。
 */
@TableName("ome_device_release")
@KeySequence("ome_device_release_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmeDeviceReleaseDO extends TenantBaseDO {

    @TableId
    private Long id;
    private String sn;
    /** user_unbind / admin_delete_device / admin_delete_user / admin_change_sn / admin_status */
    private String reason;
    private LocalDateTime releasedAt;
}

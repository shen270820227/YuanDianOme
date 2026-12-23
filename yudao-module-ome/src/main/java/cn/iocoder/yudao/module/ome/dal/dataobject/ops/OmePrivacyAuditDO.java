package cn.iocoder.yudao.module.ome.dal.dataobject.ops;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("ome_privacy_audit")
@KeySequence("ome_privacy_audit_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmePrivacyAuditDO extends TenantBaseDO {

    @TableId
    private Long id;
    private String auditNo;
    private String action;
    /** 审计对象类型：session / device / home / user / console */
    private String targetType;
    /** 审计对象标识，如会话号、设备号或用户编号 */
    private String targetId;
    /** 操作人（运营账号编号），系统自动动作为空 */
    private Long actorId;
    private String ip;
    private String result;
}

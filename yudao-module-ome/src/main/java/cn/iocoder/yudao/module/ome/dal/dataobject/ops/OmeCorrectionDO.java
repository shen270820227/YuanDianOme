package cn.iocoder.yudao.module.ome.dal.dataobject.ops;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

@TableName("ome_correction")
@KeySequence("ome_correction_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmeCorrectionDO extends TenantBaseDO {

    @TableId
    private Long id;
    private String correctionNo;
    /** 发起纠错的账号编号 */
    private Long userId;
    /** 关联的观测与信念编号 */
    private Long observationId;
    private Long beliefId;
    private String fromName;
    private String toName;
    private String source;
    /** 回流状态：pending / adopted */
    private String usedStatus;
    private Long auditedBy;
    private LocalDateTime auditedAt;
}

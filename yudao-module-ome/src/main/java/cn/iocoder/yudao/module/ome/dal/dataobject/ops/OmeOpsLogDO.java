package cn.iocoder.yudao.module.ome.dal.dataobject.ops;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("ome_ops_log")
@KeySequence("ome_ops_log_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmeOpsLogDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 操作人姓名快照，避免人员改名或删除后日志失真 */
    private String actor;
    /** 操作人编号 */
    private Long actorId;
    private String ip;
    private String action;
    private String detail;
    /** 执行结果：success / fail */
    private String result;
}

package cn.iocoder.yudao.module.ome.dal.dataobject.ops;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("ome_pipeline_dlq")
@KeySequence("ome_pipeline_dlq_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmePipelineDlqDO extends TenantBaseDO {

    @TableId
    private Long id;
    private String dlqNo;
    private Long sessionId;
    private String sessionNo;
    private Long homeId;
    private String reason;
    private Integer retryCount;
}

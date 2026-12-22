package cn.iocoder.yudao.module.ome.dal.dataobject.ops;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("ome_pipeline_job")
@KeySequence("ome_pipeline_job_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmePipelineJobDO extends TenantBaseDO {

    @TableId
    private Long id;
    private String jobNo;
    private Long sessionId;
    private String sessionNo;
    private Long homeId;
    private String stage;
    private String status;
    private String modelVersion;
    private String costText;
}

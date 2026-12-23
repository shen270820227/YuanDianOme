package cn.iocoder.yudao.module.ome.dal.dataobject.ops;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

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
    /** 当前阶段编码，对应 ome_pipeline_stage.code 或管道内置阶段 */
    private String stage;
    /** 任务状态：queued / processing / done / retry / failed */
    private String status;
    private String modelVersion;
    /** 处理耗时（毫秒） */
    private Integer durationMs;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
    private Integer attempts;
    private String errorCode;
}

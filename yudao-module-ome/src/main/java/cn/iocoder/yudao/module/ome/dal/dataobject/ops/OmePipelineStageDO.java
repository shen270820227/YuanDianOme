package cn.iocoder.yudao.module.ome.dal.dataobject.ops;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("ome_pipeline_stage")
@KeySequence("ome_pipeline_stage_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmePipelineStageDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 阶段编码：format_check / frame_extract / detect / classify / frame_fusion / state_diff */
    private String code;
    private String name;
    private Integer okCount;
    private Integer failCount;
    private String note;
    private Integer sort;
}

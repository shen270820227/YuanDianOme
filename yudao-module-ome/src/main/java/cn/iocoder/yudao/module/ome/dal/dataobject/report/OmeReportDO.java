package cn.iocoder.yudao.module.ome.dal.dataobject.report;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

@TableName("ome_report")
@KeySequence("ome_report_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmeReportDO extends TenantBaseDO {

    @TableId
    private Long id;
    private Long homeId;
    private String period;
    /** weekly / monthly */
    private String type;
    private String payloadJson;
    private LocalDateTime generatedAt;
}

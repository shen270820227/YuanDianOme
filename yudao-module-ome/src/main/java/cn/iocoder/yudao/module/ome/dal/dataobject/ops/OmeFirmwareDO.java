package cn.iocoder.yudao.module.ome.dal.dataobject.ops;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;

@TableName("ome_firmware")
@KeySequence("ome_firmware_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmeFirmwareDO extends TenantBaseDO {

    @TableId
    private Long id;
    private String version;
    private String note;
    /** 推送覆盖率（百分比 0-100） */
    private Integer coveragePct;
    /** 发布状态：gray / full */
    private String status;
    private LocalDate publishedAt;
}

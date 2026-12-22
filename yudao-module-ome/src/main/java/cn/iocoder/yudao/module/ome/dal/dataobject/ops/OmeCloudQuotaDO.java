package cn.iocoder.yudao.module.ome.dal.dataobject.ops;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

@TableName("ome_cloud_quota")
@KeySequence("ome_cloud_quota_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmeCloudQuotaDO extends TenantBaseDO {

    @TableId
    private Long id;
    private Long homeId;
    private String period;
    private Integer recogUsed;
    private Integer recogLimit;
    private Integer asrUsed;
    private Integer asrLimit;
    private Integer recipeUsed;
    private Integer recipeLimit;
    private BigDecimal cost;
    private Boolean degrade;
}

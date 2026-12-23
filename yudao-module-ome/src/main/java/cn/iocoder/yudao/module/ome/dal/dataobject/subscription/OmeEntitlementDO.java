package cn.iocoder.yudao.module.ome.dal.dataobject.subscription;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("ome_entitlement")
@KeySequence("ome_entitlement_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmeEntitlementDO extends TenantBaseDO {

    @TableId
    private Long id;
    private Long homeId;
    private String featureCode;
    private Boolean enabled;
    /** 权益来源：subscription / trial / gift */
    private String source;
    /** 来源订阅编号（source=subscription 时填写） */
    private Long sourceId;
}

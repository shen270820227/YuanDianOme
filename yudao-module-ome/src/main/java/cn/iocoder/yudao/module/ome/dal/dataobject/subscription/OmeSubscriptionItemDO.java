package cn.iocoder.yudao.module.ome.dal.dataobject.subscription;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 订阅项目：一个订阅可配置多个功能项目（云端识别、语音开放句、菜谱生成等）。
 */
@TableName("ome_subscription_item")
@KeySequence("ome_subscription_item_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmeSubscriptionItemDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 订阅编号 */
    private Long subscriptionId;
    /** 订阅项目编码 */
    private String featureCode;
    /** 订阅项目名称 */
    private String featureName;
    /** 是否启用 */
    private Boolean enabled;

}

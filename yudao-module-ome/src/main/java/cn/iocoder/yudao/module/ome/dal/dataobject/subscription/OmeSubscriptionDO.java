package cn.iocoder.yudao.module.ome.dal.dataobject.subscription;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("ome_subscription")
@KeySequence("ome_subscription_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmeSubscriptionDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 订阅设备编号：订阅按设备归属，设备被多个账号添加时各账号均可使用订阅功能 */
    private Long deviceId;
    /** 订阅开启者（首次开通/购买该订阅的账号） */
    private Long userId;
    private String planCode;
    private String planName;
    private String status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Boolean autoRenew;
    /** 订阅价格；硬件内含云服务时为空 */
    private BigDecimal price;
    /** 计费周期：year / month / none */
    private String billingCycle;

}

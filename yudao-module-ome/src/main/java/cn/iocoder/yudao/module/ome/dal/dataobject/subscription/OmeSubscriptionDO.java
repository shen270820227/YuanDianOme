package cn.iocoder.yudao.module.ome.dal.dataobject.subscription;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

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
    private Long userId;
    private Long homeId;
    private String planCode;
    private String planName;
    private String status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Boolean autoRenew;
    private String priceText;

}

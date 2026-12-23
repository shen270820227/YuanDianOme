package cn.iocoder.yudao.module.ome.dal.dataobject.order;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@TableName("ome_coupon")
@KeySequence("ome_coupon_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmeCouponDO extends TenantBaseDO {

    @TableId
    private Long id;
    private Long userId;
    private String platform;
    private String title;
    private BigDecimal amount;
    private BigDecimal threshold;
    /** unused / used / expired */
    private String status;
    private LocalDate expireDate;
}

package cn.iocoder.yudao.module.ome.dal.dataobject.order;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("ome_order")
@KeySequence("ome_order_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmeOrderDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 下单账号编号 */
    private Long userId;
    private String orderNo;
    private String platform;
    private String channel;
    private String externalOrderId;
    private String status;
    private BigDecimal amount;
    private BigDecimal freight;
    private Long addressId;
    private String payloadJson;
    private BigDecimal commission;
    /** 跳转状态：pending / done / cancelled */
    private String jumpStatus;
    /** 核销状态：unverified / pending_arrival / pending_ship / verified */
    private String verifyStatus;
    private LocalDateTime verifiedAt;
    private Long verifiedBy;

}

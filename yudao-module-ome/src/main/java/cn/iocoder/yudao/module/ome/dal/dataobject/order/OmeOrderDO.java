package cn.iocoder.yudao.module.ome.dal.dataobject.order;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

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
    private Long userId;
    private Long homeId;
    private String orderNo;
    private String platform;
    private String channel;
    private String externalOrderId;
    private String status;
    private BigDecimal amount;
    private BigDecimal freight;
    private Long addressId;
    private String payloadJson;
    private String itemsText;
    private BigDecimal commission;
    private String jumpStatus;
    private String verifyStatus;

}

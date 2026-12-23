package cn.iocoder.yudao.module.ome.dal.dataobject.order;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

@TableName("ome_order_item")
@KeySequence("ome_order_item_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmeOrderItemDO extends TenantBaseDO {

    @TableId
    private Long id;
    private Long orderId;
    private String name;
    private String spec;
    private Integer qty;
    private BigDecimal price;
    private String icon;
}

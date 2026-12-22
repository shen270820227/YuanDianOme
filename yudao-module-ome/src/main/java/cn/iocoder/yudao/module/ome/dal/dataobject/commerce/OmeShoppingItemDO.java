package cn.iocoder.yudao.module.ome.dal.dataobject.commerce;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

@TableName("ome_shopping_item")
@KeySequence("ome_shopping_item_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmeShoppingItemDO extends TenantBaseDO {

    @TableId
    private Long id;
    private Long listId;
    private String name;
    private String category;
    private BigDecimal quantity;
    private String unit;
    private String source;
    private Boolean checked;
}

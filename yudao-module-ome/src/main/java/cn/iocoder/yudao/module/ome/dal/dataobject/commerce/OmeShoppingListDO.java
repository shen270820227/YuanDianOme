package cn.iocoder.yudao.module.ome.dal.dataobject.commerce;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("ome_shopping_list")
@KeySequence("ome_shopping_list_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmeShoppingListDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 所属家庭空间编号 */
    private Long homeId;
    /** 创建账号编号 */
    private Long userId;
    /** open / done / cancelled */
    private String status;
}

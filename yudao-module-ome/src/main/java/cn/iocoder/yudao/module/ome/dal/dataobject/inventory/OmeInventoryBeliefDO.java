package cn.iocoder.yudao.module.ome.dal.dataobject.inventory;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("ome_inventory_belief")
@KeySequence("ome_inventory_belief_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmeInventoryBeliefDO extends TenantBaseDO {

    @TableId
    private Long id;
    private Long homeId;
    private Long deviceId;
    private String zone;
    private String category;
    private String name;
    private BigDecimal quantityMin;
    private BigDecimal quantityMax;
    private String unit;
    private Integer confidence;
    private LocalDateTime addedAt;
    private LocalDateTime expireAt;
    private String expireSource;
    private Long lastSeenSessionId;
    private LocalDateTime lastSeenAt;
    /** active / pending_confirm / consumed / removed / expired */
    private String status;
    /** vision / ocr / voice / user / order_delivery */
    private String source;

    /** 食材真实图片地址，由后端按会话关联抓拍 keyframe 后填充 */
    @TableField(exist = false)
    private String imageUrl;
}

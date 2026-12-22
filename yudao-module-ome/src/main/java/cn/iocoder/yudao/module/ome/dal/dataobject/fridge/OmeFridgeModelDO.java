package cn.iocoder.yudao.module.ome.dal.dataobject.fridge;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("ome_fridge_model")
@KeySequence("ome_fridge_model_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmeFridgeModelDO extends TenantBaseDO {

    @TableId
    private Long id;
    private String skuCode;
    private String brand;
    private String doorType;
    private String color;
    private String capacity;
    private String fridgeCapacity;
    private String freezerCapacity;
    private String size;
    private String openType;
    private String imageUrl;

}

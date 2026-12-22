package cn.iocoder.yudao.module.ome.dal.dataobject.ops;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("ome_ops_setting")
@KeySequence("ome_ops_setting_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmeOpsSettingDO extends TenantBaseDO {

    @TableId
    private Long id;
    private Boolean doorAlert;
    private Boolean powerAlert;
    private Boolean lensAlert;
    private Boolean nightQuiet;
    private Boolean clipDelete;
    private Boolean careSignalOnly;
}

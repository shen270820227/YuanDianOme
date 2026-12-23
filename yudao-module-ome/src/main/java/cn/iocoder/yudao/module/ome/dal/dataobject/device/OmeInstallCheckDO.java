package cn.iocoder.yudao.module.ome.dal.dataobject.device;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("ome_install_check")
@KeySequence("ome_install_check_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmeInstallCheckDO extends TenantBaseDO {

    @TableId
    private Long id;
    private Long deviceId;
    private Boolean cameraOk;
    private Boolean tofOk;
    private Boolean micOk;
    private Boolean speakerOk;
    private Boolean networkOk;
    private String resultJson;
    /** 自检结果：pass / fail / recheck */
    private String result;
    private String note;
}

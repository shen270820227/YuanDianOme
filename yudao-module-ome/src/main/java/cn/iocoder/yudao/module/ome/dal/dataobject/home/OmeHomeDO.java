package cn.iocoder.yudao.module.ome.dal.dataobject.home;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("ome_home")
@KeySequence("ome_home_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmeHomeDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 家庭名称 */
    private String name;
    /** 户主会员编号 */
    private Long ownerUserId;
    /** 城市 */
    private String city;
    /** 是否开启亲情守护 */
    private Boolean careEnabled;

}

package cn.iocoder.yudao.module.ome.dal.dataobject.home;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("ome_home_member")
@KeySequence("ome_home_member_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmeHomeMemberDO extends TenantBaseDO {

    @TableId
    private Long id;
    private Long homeId;
    private Long userId;
    /** owner / member */
    private String role;
    /** self / parent / child / other */
    private String careRelation;
    /** active / invited / disabled */
    private String status;

}

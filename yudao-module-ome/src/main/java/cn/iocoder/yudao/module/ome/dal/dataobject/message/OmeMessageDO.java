package cn.iocoder.yudao.module.ome.dal.dataobject.message;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("ome_message")
@KeySequence("ome_message_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmeMessageDO extends TenantBaseDO {

    @TableId
    private Long id;
    private Long userId;
    private String type;
    private String title;
    private String summary;
    private Long deviceId;
    private Long homeId;
    private Boolean unread;

}

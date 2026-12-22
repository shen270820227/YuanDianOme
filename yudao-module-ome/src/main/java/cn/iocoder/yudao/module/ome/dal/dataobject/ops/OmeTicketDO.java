package cn.iocoder.yudao.module.ome.dal.dataobject.ops;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("ome_ticket")
@KeySequence("ome_ticket_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmeTicketDO extends TenantBaseDO {

    @TableId
    private Long id;
    private String ticketNo;
    private Long homeId;
    private String type;
    private String detail;
    private String status;
}

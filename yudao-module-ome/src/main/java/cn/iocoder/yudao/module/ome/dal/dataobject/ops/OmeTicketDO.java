package cn.iocoder.yudao.module.ome.dal.dataobject.ops;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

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
    /** 提单账号编号 */
    private Long userId;
    /** 关联设备编号（可选） */
    private Long deviceId;
    private String type;
    private String detail;
    /** 工单状态：open / processing / done */
    private String status;
    private String assignee;
    private LocalDateTime resolvedAt;
    private String resolution;
}

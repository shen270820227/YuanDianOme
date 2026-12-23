package cn.iocoder.yudao.module.ome.dal.dataobject.guard;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

@TableName("ome_alert_event")
@KeySequence("ome_alert_event_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmeAlertEventDO extends TenantBaseDO {

    @TableId
    private Long id;
    private String alertNo;
    private Long homeId;
    private Long deviceId;
    private String type;
    private String severity;
    /** 告警载荷，detail 说明文案保存在 payload_json.detail */
    private String payloadJson;
    /** 告警状态：open / acked / closed */
    private String status;
    private LocalDateTime ackedAt;
    private Long ackedBy;
    private LocalDateTime closedAt;
    private Long closedBy;
}

package cn.iocoder.yudao.module.ome.dal.dataobject.event;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("ome_domain_event")
@KeySequence("ome_domain_event_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmeDomainEventDO extends TenantBaseDO {

    @TableId
    private Long id;
    private String eventId;
    private String topic;
    private String payloadJson;
    /** published / consumed / dlq */
    private String status;
}

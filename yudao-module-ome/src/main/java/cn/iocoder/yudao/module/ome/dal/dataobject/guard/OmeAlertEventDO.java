package cn.iocoder.yudao.module.ome.dal.dataobject.guard;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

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
    private String payloadJson;
    private String detail;
    private String status;
}

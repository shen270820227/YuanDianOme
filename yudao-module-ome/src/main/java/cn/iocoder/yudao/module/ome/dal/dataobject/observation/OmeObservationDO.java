package cn.iocoder.yudao.module.ome.dal.dataobject.observation;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("ome_observation")
@KeySequence("ome_observation_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmeObservationDO extends TenantBaseDO {

    @TableId
    private Long id;
    private Long sessionId;
    private Long deviceId;
    private Long homeId;
    private String zone;
    /** detect / ocr / voice / user */
    private String type;
    private String name;
    private String category;
    private String rawJson;
    private Integer confidence;
    private String modelVersion;
    private String clipStatus;
    private String displayName;
}

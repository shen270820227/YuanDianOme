package cn.iocoder.yudao.module.ome.dal.dataobject.voice;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("ome_voice_interaction")
@KeySequence("ome_voice_interaction_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmeVoiceInteractionDO extends TenantBaseDO {

    @TableId
    private Long id;
    private Long deviceId;
    private Long homeId;
    private Long sessionId;
    private String asrText;
    private String intent;
    private String toolsJson;
    private String responseText;
    private Integer latencyMs;
    private Boolean confirmed;
    private String confirmText;
    private String resultText;
}

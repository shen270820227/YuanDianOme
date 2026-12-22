package cn.iocoder.yudao.module.ome.dal.dataobject.clarify;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

@TableName("ome_clarification")
@KeySequence("ome_clarification_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmeClarificationDO extends TenantBaseDO {

    @TableId
    private Long id;
    private Long homeId;
    private Long deviceId;
    private Long sessionId;
    private Long beliefId;
    private String question;
    private String guess;
    private String candidates;
    private Integer confidence;
    private Boolean urged;
    private String optionsJson;
    /** voice / app */
    private String channel;
    /** pending / answered / skipped / expired */
    private String status;
    private String answerJson;
    private LocalDateTime answeredAt;
    private Long answeredBy;
}

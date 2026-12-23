package cn.iocoder.yudao.module.ome.dal.dataobject.clarify;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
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
    private Long deviceId;
    private Long sessionId;
    private Long beliefId;
    private String question;
    /** 催办次数与最近催办信息 */
    private Integer urgeCount;
    private LocalDateTime lastUrgedAt;
    private Long lastUrgedBy;
    private String optionsJson;
    /** voice / app */
    private String channel;
    /** pending / answered / skipped / expired */
    private String status;
    private String answerJson;
    private LocalDateTime answeredAt;
    private Long answeredBy;

    /** 待确认物品的抓拍图地址，由后端按会话关联 keyframe 后填充 */
    @TableField(exist = false)
    private String imageUrl;
}

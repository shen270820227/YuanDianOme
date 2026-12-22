package cn.iocoder.yudao.module.ome.dal.dataobject.media;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

@TableName("ome_media_asset")
@KeySequence("ome_media_asset_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OmeMediaAssetDO extends TenantBaseDO {

    @TableId
    private Long id;
    private Long sessionId;
    private Long deviceId;
    /** event_clip / keyframe / package_photo */
    private String mediaType;
    private String ossKey;
    private String mime;
    private Integer durationMs;
    private Long size;
    private String checksum;
    /** intent / uploaded / expired */
    private String status;
    private LocalDateTime expiresAt;
}

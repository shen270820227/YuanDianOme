package cn.iocoder.yudao.module.ome.dal.mysql.media;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.ome.dal.dataobject.media.OmeMediaAssetDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface OmeMediaAssetMapper extends BaseMapperX<OmeMediaAssetDO> {

    default OmeMediaAssetDO selectBySessionIdAndChecksum(Long sessionId, String checksum) {
        return selectOne(new LambdaQueryWrapperX<OmeMediaAssetDO>()
                .eq(OmeMediaAssetDO::getSessionId, sessionId)
                .eq(OmeMediaAssetDO::getChecksum, checksum));
    }

    default List<OmeMediaAssetDO> selectListBySessionId(Long sessionId) {
        return selectList(OmeMediaAssetDO::getSessionId, sessionId);
    }

    default OmeMediaAssetDO selectUploadedKeyframeBySessionId(Long sessionId) {
        if (sessionId == null) {
            return null;
        }
        return selectOne(new LambdaQueryWrapperX<OmeMediaAssetDO>()
                .eq(OmeMediaAssetDO::getSessionId, sessionId)
                .eq(OmeMediaAssetDO::getMediaType, "keyframe")
                .eq(OmeMediaAssetDO::getStatus, "uploaded")
                .orderByDesc(OmeMediaAssetDO::getId)
                .last("LIMIT 1"));
    }

    default OmeMediaAssetDO selectLatestUploadedKeyframeBySessionIds(List<Long> sessionIds) {
        if (sessionIds == null || sessionIds.isEmpty()) {
            return null;
        }
        return selectOne(new LambdaQueryWrapperX<OmeMediaAssetDO>()
                .in(OmeMediaAssetDO::getSessionId, sessionIds)
                .eq(OmeMediaAssetDO::getMediaType, "keyframe")
                .eq(OmeMediaAssetDO::getStatus, "uploaded")
                .orderByDesc(OmeMediaAssetDO::getId)
                .last("LIMIT 1"));
    }
}

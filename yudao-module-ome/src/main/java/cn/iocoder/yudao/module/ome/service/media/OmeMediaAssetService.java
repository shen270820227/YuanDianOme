package cn.iocoder.yudao.module.ome.service.media;

import cn.iocoder.yudao.module.ome.controller.app.media.vo.AppOmeMediaCallbackReqVO;
import cn.iocoder.yudao.module.ome.controller.app.media.vo.AppOmeMediaUploadIntentReqVO;
import cn.iocoder.yudao.module.ome.controller.app.media.vo.AppOmeMediaUploadIntentRespVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.media.OmeMediaAssetDO;

import java.util.List;

public interface OmeMediaAssetService {

    AppOmeMediaUploadIntentRespVO createUploadIntent(AppOmeMediaUploadIntentReqVO reqVO);

    void callback(AppOmeMediaCallbackReqVO reqVO);

    List<OmeMediaAssetDO> getReplayList(Long userId, Long homeId);

    /**
     * 校验当前用户是否有权播放指定回看视频
     */
    OmeMediaAssetDO validateReplayAccess(Long userId, Long assetId);

    /**
     * 校验当前用户是否有权查看指定关键帧抓拍图
     */
    OmeMediaAssetDO validateKeyframeAccess(Long userId, Long assetId);
}

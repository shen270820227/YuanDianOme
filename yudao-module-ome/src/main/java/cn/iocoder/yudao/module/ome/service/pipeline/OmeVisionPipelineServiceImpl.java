package cn.iocoder.yudao.module.ome.service.pipeline;

import cn.iocoder.yudao.module.ome.dal.dataobject.media.OmeMediaAssetDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.session.OmeFridgeSessionDO;
import cn.iocoder.yudao.module.ome.dal.mysql.media.OmeMediaAssetMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.session.OmeFridgeSessionMapper;
import cn.iocoder.yudao.module.ome.enums.OmeSessionStatusEnum;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OmeVisionPipelineServiceImpl implements OmeVisionPipelineService {

    @Resource
    private OmeFridgeSessionMapper sessionMapper;
    @Resource
    private OmeMediaAssetMapper mediaAssetMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void processSession(Long sessionId) {
        OmeFridgeSessionDO session = sessionMapper.selectById(sessionId);
        if (session == null) {
            return;
        }
        List<OmeMediaAssetDO> assets = mediaAssetMapper.selectListBySessionId(sessionId);
        boolean uploaded = assets.stream().anyMatch(asset -> "uploaded".equals(asset.getStatus()));
        if (!uploaded) {
            OmeFridgeSessionDO update = new OmeFridgeSessionDO();
            update.setId(sessionId);
            update.setStatus(OmeSessionStatusEnum.UPLOADING.getStatus());
            sessionMapper.updateById(update);
            return;
        }
        OmeFridgeSessionDO update = new OmeFridgeSessionDO();
        update.setId(sessionId);
        update.setStatus(OmeSessionStatusEnum.FAILED.getStatus());
        update.setFailReason("识别服务未接入，无法生成观测结果");
        sessionMapper.updateById(update);
    }
}

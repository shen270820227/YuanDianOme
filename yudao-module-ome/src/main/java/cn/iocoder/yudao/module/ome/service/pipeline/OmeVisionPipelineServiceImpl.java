package cn.iocoder.yudao.module.ome.service.pipeline;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.module.infra.service.file.FileService;
import cn.iocoder.yudao.module.ome.dal.dataobject.media.OmeMediaAssetDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.observation.OmeObservationDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.session.OmeFridgeSessionDO;
import cn.iocoder.yudao.module.ome.dal.mysql.media.OmeMediaAssetMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.observation.OmeObservationMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.session.OmeFridgeSessionMapper;
import cn.iocoder.yudao.module.ome.enums.OmeSessionStatusEnum;
import cn.iocoder.yudao.module.ome.service.admin.OmeOpsSettingService;
import cn.iocoder.yudao.module.ome.service.ops.OmeQuotaService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class OmeVisionPipelineServiceImpl implements OmeVisionPipelineService {

    @Resource
    private OmeFridgeSessionMapper sessionMapper;
    @Resource
    private OmeMediaAssetMapper mediaAssetMapper;
    @Resource
    private OmeObservationMapper observationMapper;
    @Resource
    private OmeOpsSettingService opsSettingService;
    @Resource
    private OmeQuotaService quotaService;
    @Resource
    private FileService fileService;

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
        // 同一会话只消耗一次识别配额，重复回调仅补做片段隐私处理
        boolean processed = OmeSessionStatusEnum.FAILED.getStatus().equals(session.getStatus())
                || OmeSessionStatusEnum.DONE.getStatus().equals(session.getStatus());
        if (!processed) {
            // 识别配额：超限后进入降级状态，不再消耗云端识别能力
            boolean allowed = quotaService.consume(session.getHomeId(), "recog");
            OmeFridgeSessionDO update = new OmeFridgeSessionDO();
            update.setId(sessionId);
            update.setStatus(OmeSessionStatusEnum.FAILED.getStatus());
            update.setFailReason(allowed ? "识别服务未接入，无法生成观测结果"
                    : "本月云端识别配额已用尽，已降级为待确认队列");
            sessionMapper.updateById(update);
        }
        // 识别流程结束后按“识别后删除片段”开关处理原始事件片段与片段状态
        applyClipPrivacyPolicy(sessionId, assets);
    }

    private void applyClipPrivacyPolicy(Long sessionId, List<OmeMediaAssetDO> assets) {
        boolean clipDelete = opsSettingService.isClipDeleteEnabled();
        if (clipDelete) {
            for (OmeMediaAssetDO asset : assets) {
                if (!"event_clip".equals(asset.getMediaType()) || !"uploaded".equals(asset.getStatus())) {
                    continue;
                }
                if (asset.getOssKey() != null) {
                    try {
                        fileService.deleteFileByPath(asset.getOssKey());
                    } catch (Exception ex) {
                        log.warn("[applyClipPrivacyPolicy][asset({}) 删除原片失败，仅做逻辑删除]", asset.getId(), ex);
                    }
                }
                OmeMediaAssetDO assetUpdate = new OmeMediaAssetDO();
                assetUpdate.setId(asset.getId());
                assetUpdate.setStatus("deleted");
                mediaAssetMapper.updateById(assetUpdate);
            }
        }
        // 观测结果的展示文案（含片段是否已删除）统一由查询侧按媒体资产与系统设置派生，不在观测表冗余存储
    }
}

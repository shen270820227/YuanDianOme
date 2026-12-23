package cn.iocoder.yudao.module.ome.service.media;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.infra.controller.admin.file.vo.file.FilePresignedUrlRespVO;
import cn.iocoder.yudao.module.infra.service.file.FileService;
import cn.iocoder.yudao.module.ome.controller.app.media.vo.AppOmeMediaCallbackReqVO;
import cn.iocoder.yudao.module.ome.controller.app.media.vo.AppOmeMediaUploadIntentReqVO;
import cn.iocoder.yudao.module.ome.controller.app.media.vo.AppOmeMediaUploadIntentRespVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeDeviceDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.media.OmeMediaAssetDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.session.OmeFridgeSessionDO;
import cn.iocoder.yudao.module.ome.dal.mysql.media.OmeMediaAssetMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.session.OmeFridgeSessionMapper;
import cn.iocoder.yudao.module.ome.service.device.OmeDeviceService;
import cn.iocoder.yudao.module.ome.service.home.OmeHomeService;
import cn.iocoder.yudao.module.ome.enums.OmeEventTopicConstants;
import cn.iocoder.yudao.module.ome.enums.OmeSessionStatusEnum;
import cn.iocoder.yudao.module.ome.framework.config.OmeProperties;
import cn.iocoder.yudao.module.ome.service.event.OmeDomainEventPublisher;
import cn.iocoder.yudao.module.ome.service.pipeline.OmeVisionPipelineService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.ome.enums.ErrorCodeConstants.MEDIA_CHECKSUM_REQUIRED;
import static cn.iocoder.yudao.module.ome.enums.ErrorCodeConstants.MEDIA_NOT_EXISTS;
import static cn.iocoder.yudao.module.ome.enums.ErrorCodeConstants.MEDIA_PRESIGN_FAILED;
import static cn.iocoder.yudao.module.ome.enums.ErrorCodeConstants.SESSION_NOT_EXISTS;

@Service
@Validated
@Slf4j
public class OmeMediaAssetServiceImpl implements OmeMediaAssetService {

    @Resource
    private OmeFridgeSessionMapper sessionMapper;
    @Resource
    private OmeMediaAssetMapper mediaAssetMapper;
    @Resource
    private FileService fileService;
    @Resource
    private OmeProperties omeProperties;
    @Resource
    private OmeDomainEventPublisher eventPublisher;
    @Resource
    private OmeVisionPipelineService visionPipelineService;
    @Resource
    private OmeDeviceService deviceService;
    @Resource
    private OmeHomeService homeService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppOmeMediaUploadIntentRespVO createUploadIntent(AppOmeMediaUploadIntentReqVO reqVO) {
        if (StrUtil.isBlank(reqVO.getChecksum())) {
            throw exception(MEDIA_CHECKSUM_REQUIRED);
        }
        OmeFridgeSessionDO session = sessionMapper.selectBySessionNo(reqVO.getSessionNo());
        if (session == null) {
            throw exception(SESSION_NOT_EXISTS);
        }
        OmeMediaAssetDO exists = mediaAssetMapper.selectBySessionIdAndChecksum(session.getId(), reqVO.getChecksum());
        if (exists != null) {
            return toResp(exists, exists.getOssKey(), exists.getOssKey());
        }
        String filename = StrUtil.blankToDefault(reqVO.getFilename(), reqVO.getChecksum());
        String directory = omeProperties.getMedia().getRawPrefix() + "/" + reqVO.getDeviceId() + "/" + session.getSessionNo();
        FilePresignedUrlRespVO presign;
        try {
            presign = fileService.presignPutUrl(filename, directory);
        } catch (Exception ex) {
            log.error("[createUploadIntent][sessionNo({}) 预签名失败]", reqVO.getSessionNo(), ex);
            throw exception(MEDIA_PRESIGN_FAILED);
        }
        if (presign == null || StrUtil.isBlank(presign.getUploadUrl())) {
            throw exception(MEDIA_PRESIGN_FAILED);
        }
        String ossKey = StrUtil.blankToDefault(presign.getPath(), directory + "/" + filename);
        String uploadUrl = presign.getUploadUrl();
        String visitUrl = StrUtil.blankToDefault(presign.getUrl(), uploadUrl);
        OmeMediaAssetDO asset = OmeMediaAssetDO.builder()
                .sessionId(session.getId())
                .deviceId(reqVO.getDeviceId())
                .mediaType(reqVO.getMediaType())
                .ossKey(ossKey)
                .mime(reqVO.getMime())
                .durationMs(reqVO.getDurationMs())
                .size(reqVO.getSize())
                .checksum(reqVO.getChecksum())
                .status("intent")
                .expiresAt(LocalDateTime.now().plusSeconds(omeProperties.getMedia().getPresignExpireSeconds()))
                .build();
        mediaAssetMapper.insert(asset);
        OmeFridgeSessionDO update = new OmeFridgeSessionDO();
        update.setId(session.getId());
        update.setStatus(OmeSessionStatusEnum.UPLOADING.getStatus());
        sessionMapper.updateById(update);
        return toResp(asset, uploadUrl, visitUrl);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void callback(AppOmeMediaCallbackReqVO reqVO) {
        OmeFridgeSessionDO session = sessionMapper.selectBySessionNo(reqVO.getSessionNo());
        if (session == null) {
            throw exception(SESSION_NOT_EXISTS);
        }
        OmeMediaAssetDO asset = mediaAssetMapper.selectBySessionIdAndChecksum(session.getId(), reqVO.getChecksum());
        if (asset == null) {
            throw exception(MEDIA_NOT_EXISTS);
        }
        if (!"uploaded".equals(asset.getStatus())) {
            OmeMediaAssetDO update = new OmeMediaAssetDO();
            update.setId(asset.getId());
            update.setStatus("uploaded");
            mediaAssetMapper.updateById(update);
            eventPublisher.publish(OmeEventTopicConstants.MEDIA_UPLOADED, session.getSessionNo() + ":" + reqVO.getChecksum(), Map.of(
                    "sessionId", session.getId(),
                    "ossKey", asset.getOssKey(),
                    "checksum", reqVO.getChecksum()
            ));
        }
        if (session.getClosedAt() != null) {
            visionPipelineService.processSession(session.getId());
        }
    }

    @Override
    public List<OmeMediaAssetDO> getReplayList(Long userId, Long homeId) {
        List<OmeDeviceDO> devices = deviceService.getDeviceListByUserId(userId);
        if (homeId != null) {
            homeService.validateHomeAccess(userId, homeId);
            devices = devices.stream().filter(device -> homeId.equals(device.getHomeId())).toList();
        }
        if (devices.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> deviceIds = devices.stream().map(OmeDeviceDO::getId).collect(Collectors.toList());
        return mediaAssetMapper.selectList(new cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX<OmeMediaAssetDO>()
                .in(OmeMediaAssetDO::getDeviceId, deviceIds)
                .eq(OmeMediaAssetDO::getMediaType, "event_clip")
                .eq(OmeMediaAssetDO::getStatus, "uploaded")
                .orderByDesc(OmeMediaAssetDO::getId));
    }

    @Override
    public OmeMediaAssetDO validateReplayAccess(Long userId, Long assetId) {
        OmeMediaAssetDO asset = validateMediaAccess(userId, assetId, "event_clip");
        if (!"uploaded".equals(asset.getStatus())) {
            throw exception(MEDIA_NOT_EXISTS);
        }
        return asset;
    }

    @Override
    public OmeMediaAssetDO validateKeyframeAccess(Long userId, Long assetId) {
        return validateMediaAccess(userId, assetId, "keyframe");
    }

    private OmeMediaAssetDO validateMediaAccess(Long userId, Long assetId, String mediaType) {
        OmeMediaAssetDO asset = mediaAssetMapper.selectById(assetId);
        if (asset == null || !mediaType.equals(asset.getMediaType())) {
            throw exception(MEDIA_NOT_EXISTS);
        }
        List<OmeDeviceDO> devices = deviceService.getDeviceListByUserId(userId);
        boolean owned = devices.stream().anyMatch(device -> device.getId().equals(asset.getDeviceId()));
        if (!owned) {
            throw exception(MEDIA_NOT_EXISTS);
        }
        return asset;
    }

    private AppOmeMediaUploadIntentRespVO toResp(OmeMediaAssetDO asset, String uploadUrl, String visitUrl) {
        AppOmeMediaUploadIntentRespVO respVO = new AppOmeMediaUploadIntentRespVO();
        respVO.setAssetId(asset.getId());
        respVO.setOssKey(asset.getOssKey());
        respVO.setUploadUrl(uploadUrl);
        respVO.setVisitUrl(visitUrl);
        respVO.setExpireSeconds(omeProperties.getMedia().getPresignExpireSeconds());
        return respVO;
    }
}

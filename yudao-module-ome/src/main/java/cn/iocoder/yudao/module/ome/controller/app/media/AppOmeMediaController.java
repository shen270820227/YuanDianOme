package cn.iocoder.yudao.module.ome.controller.app.media;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.ome.controller.app.media.vo.AppOmeMediaCallbackReqVO;
import cn.iocoder.yudao.module.ome.controller.app.media.vo.AppOmeMediaUploadIntentReqVO;
import cn.iocoder.yudao.module.ome.controller.app.media.vo.AppOmeMediaUploadIntentRespVO;
import cn.iocoder.yudao.module.ome.framework.config.OmeProperties;
import cn.iocoder.yudao.module.ome.service.media.OmeMediaAssetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.module.ome.enums.ErrorCodeConstants.DEVICE_INGEST_UNAUTHORIZED;

@Tag(name = "设备 - 媒体直传")
@RestController
@RequestMapping("/ome/media")
@Validated
public class AppOmeMediaController {

    @Resource
    private OmeMediaAssetService mediaAssetService;
    @Resource
    private OmeProperties omeProperties;

    @PostMapping("/upload-intent")
    @PermitAll
    @Operation(summary = "申请短时效预签名上传，媒体不经过业务网关")
    public CommonResult<AppOmeMediaUploadIntentRespVO> uploadIntent(
            @RequestHeader(value = "X-Ome-Device-Secret", required = false) String secret,
            @Valid @RequestBody AppOmeMediaUploadIntentReqVO reqVO) {
        checkSecret(secret);
        return success(mediaAssetService.createUploadIntent(reqVO));
    }

    @PostMapping("/callback")
    @PermitAll
    @Operation(summary = "上传完成回调，按 session_id + checksum 幂等")
    public CommonResult<Boolean> callback(
            @RequestHeader(value = "X-Ome-Device-Secret", required = false) String secret,
            @Valid @RequestBody AppOmeMediaCallbackReqVO reqVO) {
        checkSecret(secret);
        mediaAssetService.callback(reqVO);
        return success(true);
    }

    private void checkSecret(String secret) {
        if (secret == null || !secret.equals(omeProperties.getDevice().getIngestSecret())) {
            throw exception(DEVICE_INGEST_UNAUTHORIZED);
        }
    }
}

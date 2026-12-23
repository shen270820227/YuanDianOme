package cn.iocoder.yudao.module.ome.controller.app.media;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.ome.controller.app.media.vo.AppOmeMediaCallbackReqVO;
import cn.iocoder.yudao.module.ome.controller.app.media.vo.AppOmeMediaReplayRespVO;
import cn.iocoder.yudao.module.ome.controller.app.media.vo.AppOmeMediaUploadIntentReqVO;
import cn.iocoder.yudao.module.ome.controller.app.media.vo.AppOmeMediaUploadIntentRespVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.media.OmeMediaAssetDO;
import cn.iocoder.yudao.module.ome.framework.config.OmeProperties;
import cn.iocoder.yudao.module.ome.service.media.OmeMediaAssetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.util.List;
import java.util.Set;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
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

    @GetMapping("/list")
    @Operation(summary = "获得当前用户可回看的媒体列表")
    public CommonResult<List<AppOmeMediaReplayRespVO>> getReplayList(@RequestParam(value = "homeId", required = false) String homeId) {
        Long parsedHomeId = StrUtil.isNumeric(homeId) ? Long.valueOf(homeId) : null;
        List<OmeMediaAssetDO> list = mediaAssetService.getReplayList(getLoginUserId(), parsedHomeId);
        return success(list.stream().map(this::toReplay).toList());
    }

    private AppOmeMediaReplayRespVO toReplay(OmeMediaAssetDO asset) {
        AppOmeMediaReplayRespVO vo = new AppOmeMediaReplayRespVO();
        vo.setId(asset.getId());
        vo.setSessionId(asset.getSessionId());
        vo.setDeviceId(asset.getDeviceId());
        vo.setMediaType(asset.getMediaType());
        vo.setOssKey(asset.getOssKey());
        vo.setMime(asset.getMime());
        vo.setDurationMs(asset.getDurationMs());
        vo.setSize(asset.getSize());
        vo.setStatus(asset.getStatus());
        vo.setCreateTime(asset.getCreateTime());
        String originalName = StrUtil.blankToDefault(FileUtil.getName(asset.getOssKey()), "开门回看.mp4");
        vo.setOriginalName(originalName);
        // 统一通过业务后端的同源流式代理播放，避免真机访问独立回看端口时受限
        String backendBase = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        vo.setPlayUrl(backendBase + "/app-api/ome/media/stream/" + asset.getId());
        return vo;
    }

    @GetMapping("/stream/{id}")
    @Operation(summary = "回看视频流代理（支持 Range，需登录）")
    public void stream(@PathVariable("id") Long id,
                       @RequestHeader(value = "Range", required = false) String range,
                       HttpServletResponse response) throws Exception {
        try {
            mediaAssetService.validateReplayAccess(getLoginUserId(), id);
        } catch (Exception ex) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String replayBaseUrl = StrUtil.removeSuffix(
                StrUtil.blankToDefault(omeProperties.getMedia().getReplayBaseUrl(), "http://127.0.0.1:3000"), "/");
        String target = replayBaseUrl + "/api/videos/local-" + id + "/play";
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) URI.create(target).toURL().openConnection();
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(15000);
            conn.setRequestMethod("GET");
            if (StrUtil.isNotBlank(range)) {
                conn.setRequestProperty("Range", range);
            }
            int status = conn.getResponseCode();
            response.setStatus(status);
            Set<String> headers = Set.of("Content-Type", "Content-Length", "Content-Range", "Accept-Ranges");
            for (String name : headers) {
                String value = conn.getHeaderField(name);
                if (value != null) {
                    response.setHeader(name, value);
                }
            }
            if (status >= 400) {
                return;
            }
            try (InputStream in = conn.getInputStream(); OutputStream out = response.getOutputStream()) {
                byte[] buffer = new byte[64 * 1024];
                int len;
                while ((len = in.read(buffer)) != -1) {
                    out.write(buffer, 0, len);
                }
                out.flush();
            }
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    @GetMapping("/keyframe/{id}")
    @Operation(summary = "待确认物品抓拍图代理（需登录）")
    public void keyframe(@PathVariable("id") Long id, HttpServletResponse response) throws Exception {
        OmeMediaAssetDO asset;
        try {
            asset = mediaAssetService.validateKeyframeAccess(getLoginUserId(), id);
        } catch (Exception ex) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String replayBaseUrl = StrUtil.removeSuffix(
                StrUtil.blankToDefault(omeProperties.getMedia().getReplayBaseUrl(), "http://127.0.0.1:3000"), "/");
        String target = replayBaseUrl + "/api/keyframes/local-" + asset.getId() + ".jpg";
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) URI.create(target).toURL().openConnection();
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(15000);
            conn.setRequestMethod("GET");
            int status = conn.getResponseCode();
            if (status >= 400) {
                response.setStatus(404);
                return;
            }
            response.setStatus(200);
            response.setContentType(StrUtil.blankToDefault(asset.getMime(), "image/jpeg"));
            try (InputStream in = conn.getInputStream(); OutputStream out = response.getOutputStream()) {
                in.transferTo(out);
                out.flush();
            }
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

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

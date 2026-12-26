package cn.iocoder.yudao.module.ome.controller.app.device;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.exception.ServiceException;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.ome.controller.admin.device.vo.OmeDeviceRespVO;
import cn.iocoder.yudao.module.ome.controller.app.device.vo.AppOmeDeviceEventReqVO;
import cn.iocoder.yudao.module.ome.controller.app.device.vo.AppOmeDeviceSaveReqVO;
import cn.iocoder.yudao.module.ome.controller.app.device.vo.AppOmeDeviceSettingSaveReqVO;
import cn.iocoder.yudao.module.ome.controller.app.device.vo.AppOmeInstallCheckReqVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeDeviceSettingDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeDeviceReleaseDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeDeviceShadowDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeInstallCheckDO;
import cn.iocoder.yudao.module.ome.dal.mysql.device.OmeDeviceSettingMapper;
import cn.iocoder.yudao.module.ome.dal.dataobject.session.OmeFridgeSessionDO;
import cn.iocoder.yudao.module.ome.framework.config.OmeProperties;
import cn.iocoder.yudao.module.ome.service.device.OmeDeviceService;
import cn.iocoder.yudao.module.ome.service.device.OmeDeviceReleaseService;
import cn.iocoder.yudao.module.ome.service.device.OmeDeviceShadowService;
import cn.iocoder.yudao.module.ome.service.session.OmeFridgeSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.module.ome.enums.ErrorCodeConstants.DEVICE_INGEST_UNAUTHORIZED;
import static cn.iocoder.yudao.module.ome.enums.ErrorCodeConstants.DEVICE_RELEASED;

@Tag(name = "用户 App - 设备")
@RestController
@RequestMapping("/ome")
@Validated
public class AppOmeDeviceController {

    @Resource
    private OmeDeviceService deviceService;
    @Resource
    private OmeDeviceShadowService shadowService;
    @Resource
    private OmeFridgeSessionService sessionService;
    @Resource
    private OmeProperties omeProperties;
    @Resource
    private OmeDeviceSettingMapper deviceSettingMapper;
    @Resource
    private OmeDeviceReleaseService deviceReleaseService;

    @GetMapping("/device/list")
    @Operation(summary = "获得当前用户的设备列表")
    public CommonResult<List<OmeDeviceRespVO>> getDeviceList() {
        return success(deviceService.getDeviceListByUserId(getLoginUserId()).stream()
                .map(deviceService::toDeviceRespVO).toList());
    }

    @GetMapping("/device/get")
    @Operation(summary = "获得设备详情")
    @Parameter(name = "id", description = "编号", required = true)
    public CommonResult<OmeDeviceRespVO> getDevice(@RequestParam("id") Long id) {
        return success(deviceService.toDeviceRespVO(deviceService.validateDeviceAccess(getLoginUserId(), id)));
    }

    @PostMapping("/device/create")
    @Operation(summary = "添加设备")
    public CommonResult<Long> createDevice(@Valid @RequestBody AppOmeDeviceSaveReqVO reqVO) {
        return success(deviceService.createDevice(getLoginUserId(), reqVO));
    }

    @PutMapping("/device/update")
    @Operation(summary = "更新设备")
    public CommonResult<Boolean> updateDevice(@RequestParam("id") Long id,
                                              @Valid @RequestBody AppOmeDeviceSaveReqVO reqVO) {
        deviceService.updateDevice(getLoginUserId(), id, reqVO);
        return success(true);
    }

    @DeleteMapping("/device/delete")
    @Operation(summary = "解绑设备")
    public CommonResult<Boolean> deleteDevice(@RequestParam("id") Long id) {
        deviceService.unbindDevice(getLoginUserId(), id);
        return success(true);
    }

    @GetMapping("/device/setting")
    @Operation(summary = "获得设备功能设置")
    public CommonResult<OmeDeviceSettingDO> getSetting(@RequestParam("deviceId") Long deviceId) {
        deviceService.validateDeviceAccess(getLoginUserId(), deviceId);
        OmeDeviceSettingDO setting = deviceSettingMapper.selectByDeviceId(deviceId);
        if (setting == null) {
            setting = OmeDeviceSettingDO.builder()
                    .deviceId(deviceId)
                    .broadcast("expiry")
                    .nightMute(true)
                    .alertDoor(true)
                    .alertPower(true)
                    .alertAbnormal(true)
                    .imageConsent(true)
                    .voiceConsent(false)
                    .roommateAck(false)
                    .build();
        }
        return success(setting);
    }

    @PutMapping("/device/setting")
    @Operation(summary = "更新设备功能设置")
    public CommonResult<Boolean> updateSetting(@Valid @RequestBody AppOmeDeviceSettingSaveReqVO reqVO) {
        deviceService.validateDeviceAccess(getLoginUserId(), reqVO.getDeviceId());
        OmeDeviceSettingDO exists = deviceSettingMapper.selectByDeviceId(reqVO.getDeviceId());
        OmeDeviceSettingDO save = OmeDeviceSettingDO.builder()
                .deviceId(reqVO.getDeviceId())
                .broadcast(reqVO.getBroadcast())
                .nightMute(reqVO.getNightMute())
                .alertDoor(reqVO.getAlertDoor())
                .alertPower(reqVO.getAlertPower())
                .alertAbnormal(reqVO.getAlertAbnormal())
                .imageConsent(reqVO.getImageConsent())
                .voiceConsent(reqVO.getVoiceConsent())
                .roommateAck(reqVO.getRoommateAck())
                .build();
        if (exists == null) {
            // 首次保存时，未传字段按默认值落库，避免非空列报错
            if (save.getBroadcast() == null) save.setBroadcast("expiry");
            if (save.getNightMute() == null) save.setNightMute(true);
            if (save.getAlertDoor() == null) save.setAlertDoor(true);
            if (save.getAlertPower() == null) save.setAlertPower(true);
            if (save.getAlertAbnormal() == null) save.setAlertAbnormal(true);
            if (save.getImageConsent() == null) save.setImageConsent(true);
            if (save.getVoiceConsent() == null) save.setVoiceConsent(false);
            if (save.getRoommateAck() == null) save.setRoommateAck(false);
            deviceSettingMapper.insert(save);
        } else {
            save.setId(exists.getId());
            deviceSettingMapper.updateById(save);
        }
        return success(true);
    }

    @GetMapping("/devices/{id}/shadow")
    @Operation(summary = "设备影子：门/在线/供电/安装")
    public CommonResult<Map<String, Object>> getShadow(@PathVariable("id") Long id) {
        OmeDeviceShadowDO shadow = shadowService.getShadow(getLoginUserId(), id);
        // 状态列存标准英文枚举，对外返回时派生中文展示字段，兼容旧版小程序
        Map<String, Object> row = new java.util.LinkedHashMap<>();
        row.put("id", shadow.getId());
        row.put("deviceId", shadow.getDeviceId());
        row.put("online", shadow.getOnline());
        row.put("doorState", shadow.getDoorState());
        row.put("installStatus", shadow.getInstallStatus());
        row.put("installLabel", displayInstall(shadow.getInstallStatus()));
        row.put("powerSource", shadow.getPowerSource());
        row.put("battery", shadow.getBattery());
        row.put("lastHeartbeatAt", shadow.getLastHeartbeatAt());
        row.put("lastSessionId", shadow.getLastSessionId());
        row.put("desiredJson", shadow.getDesiredJson());
        row.put("reportedJson", shadow.getReportedJson());
        row.put("version", shadow.getVersion());
        row.put("tofCm", shadow.getTofCm());
        row.put("storagePct", shadow.getStoragePct());
        row.put("wifiRssi", shadow.getWifiRssi());
        row.put("lensStatus", shadow.getLensStatus());
        row.put("cameraStatusCode", shadow.getCameraStatus());
        row.put("micStatusCode", shadow.getMicStatus());
        row.put("speakerStatusCode", shadow.getSpeakerStatus());
        row.put("cameraStatus", displayQuality(shadow.getCameraStatus()));
        row.put("micStatus", displayQuality(shadow.getMicStatus()));
        row.put("speakerStatus", displayQuality(shadow.getSpeakerStatus()));
        return success(row);
    }

    private String displayInstall(String status) {
        if ("ok".equals(status)) {
            return "已通过";
        }
        if ("fail".equals(status)) {
            return "未通过";
        }
        if ("pending".equals(status)) {
            return "待检测";
        }
        return "需复检";
    }

    private String displayQuality(String code) {
        if ("normal".equals(code)) {
            return "正常";
        }
        if ("dirty".equals(code)) {
            return "轻微油污";
        }
        if ("abnormal".equals(code)) {
            return "异常";
        }
        if ("unknown".equals(code)) {
            return "未知";
        }
        return code == null ? "未知" : code;
    }

    @PostMapping("/devices/{id}/install-check")
    @Operation(summary = "首次上电安装自检")
    public CommonResult<OmeInstallCheckDO> installCheck(@PathVariable("id") Long id,
                                                       @Valid @RequestBody AppOmeInstallCheckReqVO reqVO) {
        OmeInstallCheckDO req = OmeInstallCheckDO.builder()
                .cameraOk(reqVO.getCameraOk())
                .tofOk(reqVO.getTofOk())
                .micOk(reqVO.getMicOk())
                .speakerOk(reqVO.getSpeakerOk())
                .networkOk(reqVO.getNetworkOk())
                .resultJson(JsonUtils.toJsonString(reqVO))
                .build();
        return success(shadowService.installCheck(getLoginUserId(), id, req));
    }

    @PostMapping("/devices/{id}/commands")
    @Operation(summary = "下发抓拍/播报/参数调整，离线时写入影子 desired")
    public CommonResult<Boolean> command(@PathVariable("id") Long id, @RequestBody Map<String, Object> command) {
        shadowService.enqueueCommand(getLoginUserId(), id, JsonUtils.toJsonString(command));
        return success(true);
    }

    @PostMapping("/device/events")
    @PermitAll
    @Operation(summary = "设备事件接入")
    public CommonResult<?> ingestEvent(@RequestHeader(value = "X-Ome-Device-Secret", required = false) String secret,
                                       @Valid @RequestBody AppOmeDeviceEventReqVO reqVO) {
        if (secret == null || !secret.equals(omeProperties.getDevice().getIngestSecret())) {
            throw exception(DEVICE_INGEST_UNAUTHORIZED);
        }
        try {
            return success(sessionService.ingestDeviceEvent(reqVO));
        } catch (ServiceException ex) {
            if (!DEVICE_RELEASED.getCode().equals(ex.getCode())) {
                throw ex;
            }
            // 让板端知道这是哪一次释放（releaseId 对应 ome_device_release.id）。
            // 板端持久化已处理的 releaseId，同一记录不会在重新配网时重复把 WiFi 清回 AP；
            // 用户再次解绑时会生成新的 releaseId，即使还没有成功心跳也能触发重置。
            CommonResult<Object> result = CommonResult.error(ex.getCode(), ex.getMessage());
            if (reqVO.getDeviceSn() != null) {
                OmeDeviceReleaseDO latest = deviceReleaseService.getLatestRelease(reqVO.getDeviceSn());
                if (latest != null) {
                    Map<String, Object> detail = new LinkedHashMap<>();
                    detail.put("releaseId", latest.getId());
                    result.setData(detail);
                }
            }
            return result;
        }
    }

}

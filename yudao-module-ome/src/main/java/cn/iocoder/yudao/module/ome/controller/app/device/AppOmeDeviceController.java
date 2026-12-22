package cn.iocoder.yudao.module.ome.controller.app.device;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.ome.controller.admin.device.vo.OmeDeviceRespVO;
import cn.iocoder.yudao.module.ome.controller.app.device.vo.AppOmeDeviceEventReqVO;
import cn.iocoder.yudao.module.ome.controller.app.device.vo.AppOmeDeviceSaveReqVO;
import cn.iocoder.yudao.module.ome.controller.app.device.vo.AppOmeInstallCheckReqVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeDeviceShadowDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeInstallCheckDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.session.OmeFridgeSessionDO;
import cn.iocoder.yudao.module.ome.framework.config.OmeProperties;
import cn.iocoder.yudao.module.ome.service.device.OmeDeviceService;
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
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.module.ome.enums.ErrorCodeConstants.DEVICE_INGEST_UNAUTHORIZED;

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

    @GetMapping("/device/list")
    @Operation(summary = "获得当前用户的设备列表")
    public CommonResult<List<OmeDeviceRespVO>> getDeviceList() {
        return success(BeanUtils.toBean(deviceService.getDeviceListByUserId(getLoginUserId()), OmeDeviceRespVO.class));
    }

    @GetMapping("/device/get")
    @Operation(summary = "获得设备详情")
    @Parameter(name = "id", description = "编号", required = true)
    public CommonResult<OmeDeviceRespVO> getDevice(@RequestParam("id") Long id) {
        return success(BeanUtils.toBean(deviceService.validateDeviceAccess(getLoginUserId(), id), OmeDeviceRespVO.class));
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

    @GetMapping("/devices/{id}/shadow")
    @Operation(summary = "设备影子：门/在线/供电/安装")
    public CommonResult<OmeDeviceShadowDO> getShadow(@PathVariable("id") Long id) {
        return success(shadowService.getShadow(getLoginUserId(), id));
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
    public CommonResult<OmeFridgeSessionDO> ingestEvent(@RequestHeader(value = "X-Ome-Device-Secret", required = false) String secret,
                                                       @Valid @RequestBody AppOmeDeviceEventReqVO reqVO) {
        if (secret == null || !secret.equals(omeProperties.getDevice().getIngestSecret())) {
            throw exception(DEVICE_INGEST_UNAUTHORIZED);
        }
        return success(sessionService.ingestDeviceEvent(reqVO));
    }

}

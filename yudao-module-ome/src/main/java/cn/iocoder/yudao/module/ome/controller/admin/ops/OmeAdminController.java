package cn.iocoder.yudao.module.ome.controller.admin.ops;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.ome.controller.admin.ops.vo.OmeAdminDeviceUpdateReqVO;
import cn.iocoder.yudao.module.ome.controller.admin.ops.vo.OmeAdminRegisterReqVO;
import cn.iocoder.yudao.module.ome.controller.admin.ops.vo.OmeAdminSettingSaveReqVO;
import cn.iocoder.yudao.module.ome.controller.admin.ops.vo.OmeAdminUserUpdateReqVO;
import cn.iocoder.yudao.module.ome.enums.OmeAdminPermissions;
import cn.iocoder.yudao.module.ome.service.admin.OmeAdminService;
import cn.iocoder.yudao.module.system.controller.admin.auth.vo.AuthLoginRespVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 运营台")
@RestController
@RequestMapping("/ome/admin")
@Validated
public class OmeAdminController {

    @Resource
    private OmeAdminService adminService;

    @GetMapping("/snapshot")
    @Operation(summary = "获得运营台全量快照")
    @PreAuthorize("@ss.hasAnyPermissions(" + OmeAdminPermissions.PAGE_QUERY_EXPRESSION + ")")
    public CommonResult<Map<String, Object>> getSnapshot() {
        return success(adminService.getSnapshot());
    }

    @GetMapping("/dashboard")
    @Operation(summary = "获得工作台指标")
    @PreAuthorize("@ss.hasPermission('" + OmeAdminPermissions.DASHBOARD_QUERY + "')")
    public CommonResult<Map<String, Object>> getDashboard() {
        return success(adminService.getDashboard());
    }

    @GetMapping("/settings")
    @Operation(summary = "获得运营设置")
    @PreAuthorize("@ss.hasPermission('" + OmeAdminPermissions.SETTING_QUERY + "')")
    public CommonResult<Map<String, Object>> getSettings() {
        return success(adminService.getSettings());
    }

    @PutMapping("/settings")
    @Operation(summary = "更新运营设置")
    @PreAuthorize("@ss.hasPermission('" + OmeAdminPermissions.SETTING_UPDATE + "')")
    public CommonResult<Boolean> updateSetting(@Valid @RequestBody OmeAdminSettingSaveReqVO reqVO) {
        adminService.updateSetting(reqVO);
        return success(true);
    }

    @PostMapping("/register")
    @PermitAll
    @Operation(summary = "注册运营账号")
    public CommonResult<AuthLoginRespVO> register(@Valid @RequestBody OmeAdminRegisterReqVO reqVO) {
        return success(adminService.register(reqVO));
    }

    @PostMapping("/alerts/{id}/close")
    @Operation(summary = "关闭设备告警")
    @PreAuthorize("@ss.hasPermission('" + OmeAdminPermissions.ALERT_UPDATE + "')")
    public CommonResult<Boolean> closeAlert(@PathVariable("id") String id) {
        adminService.closeAlert(id);
        return success(true);
    }

    @PostMapping("/clarifications/{id}/urge")
    @Operation(summary = "催办待确认")
    @PreAuthorize("@ss.hasPermission('" + OmeAdminPermissions.CLARIFICATION_UPDATE + "')")
    public CommonResult<Boolean> urgeClarification(@PathVariable("id") String id) {
        adminService.urgeClarification(id);
        return success(true);
    }

    @PostMapping("/corrections/{id}/review")
    @Operation(summary = "审核纠错回流")
    @PreAuthorize("@ss.hasPermission('" + OmeAdminPermissions.CORRECTION_UPDATE + "')")
    public CommonResult<Boolean> reviewCorrection(@PathVariable("id") String id) {
        adminService.reviewCorrection(id);
        return success(true);
    }

    @PostMapping("/subscriptions/{id}/remind")
    @Operation(summary = "发送续费提醒")
    @PreAuthorize("@ss.hasPermission('" + OmeAdminPermissions.SUBSCRIPTION_UPDATE + "')")
    public CommonResult<Boolean> remindSubscription(@PathVariable("id") String id) {
        adminService.remindSubscription(id);
        return success(true);
    }

    @PostMapping("/orders/{id}/verify")
    @Operation(summary = "到货核销")
    @PreAuthorize("@ss.hasPermission('" + OmeAdminPermissions.ORDER_UPDATE + "')")
    public CommonResult<Boolean> verifyOrder(@PathVariable("id") String id) {
        adminService.verifyOrder(id);
        return success(true);
    }

    @PostMapping("/ota/{version}/push")
    @Operation(summary = "推送固件")
    @PreAuthorize("@ss.hasPermission('" + OmeAdminPermissions.OTA_UPDATE + "')")
    public CommonResult<Boolean> pushOta(@PathVariable("version") String version) {
        adminService.pushOta(version);
        return success(true);
    }

    @PostMapping("/tickets/{id}/close")
    @Operation(summary = "完成售后工单")
    @PreAuthorize("@ss.hasPermission('" + OmeAdminPermissions.TICKET_UPDATE + "')")
    public CommonResult<Boolean> closeTicket(@PathVariable("id") String id) {
        adminService.closeTicket(id);
        return success(true);
    }

    @PostMapping("/sessions/{id}/retry")
    @Operation(summary = "补偿开门会话")
    @PreAuthorize("@ss.hasPermission('" + OmeAdminPermissions.SESSION_UPDATE + "')")
    public CommonResult<Boolean> retrySession(@PathVariable("id") String id) {
        adminService.retrySession(id);
        return success(true);
    }

    @PostMapping("/pipeline/jobs/{id}/retry")
    @Operation(summary = "重试识别任务")
    @PreAuthorize("@ss.hasPermission('" + OmeAdminPermissions.PIPELINE_UPDATE + "')")
    public CommonResult<Boolean> retryJob(@PathVariable("id") String id) {
        adminService.retryJob(id);
        return success(true);
    }

    @PostMapping("/pipeline/dlq/{id}/requeue")
    @Operation(summary = "死信重新入队")
    @PreAuthorize("@ss.hasPermission('" + OmeAdminPermissions.PIPELINE_UPDATE + "')")
    public CommonResult<Boolean> requeueDlq(@PathVariable("id") String id) {
        adminService.requeueDlq(id);
        return success(true);
    }

    @PostMapping("/devices/{id}/recheck-install")
    @Operation(summary = "发起安装自检")
    @PreAuthorize("@ss.hasPermission('" + OmeAdminPermissions.DEVICE_UPDATE + "')")
    public CommonResult<Boolean> recheckInstall(@PathVariable("id") String id) {
        adminService.recheckInstall(id);
        return success(true);
    }

    @PutMapping("/devices/{id}")
    @Operation(summary = "修改设备")
    @PreAuthorize("@ss.hasPermission('" + OmeAdminPermissions.DEVICE_UPDATE + "')")
    public CommonResult<Boolean> updateDevice(@PathVariable("id") Long id,
                                              @Valid @RequestBody OmeAdminDeviceUpdateReqVO reqVO) {
        adminService.updateDevice(id, reqVO);
        return success(true);
    }

    @DeleteMapping("/devices/{id}")
    @Operation(summary = "删除设备")
    @PreAuthorize("@ss.hasPermission('" + OmeAdminPermissions.DEVICE_DELETE + "')")
    public CommonResult<Boolean> deleteDevice(@PathVariable("id") Long id) {
        adminService.deleteDevice(id);
        return success(true);
    }

    @PutMapping("/users/{id}")
    @Operation(summary = "修改用户")
    @PreAuthorize("@ss.hasPermission('" + OmeAdminPermissions.USER_UPDATE + "')")
    public CommonResult<Boolean> updateUser(@PathVariable("id") Long id,
                                            @Valid @RequestBody OmeAdminUserUpdateReqVO reqVO) {
        adminService.updateUser(id, reqVO);
        return success(true);
    }

    @DeleteMapping("/users/{id}")
    @Operation(summary = "删除用户")
    @PreAuthorize("@ss.hasPermission('" + OmeAdminPermissions.USER_DELETE + "')")
    public CommonResult<Boolean> deleteUser(@PathVariable("id") Long id) {
        adminService.deleteUser(id);
        return success(true);
    }
}

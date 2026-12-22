package cn.iocoder.yudao.module.ome.controller.app.guard;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.ome.dal.dataobject.guard.OmeAlertEventDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.report.OmeReportDO;
import cn.iocoder.yudao.module.ome.service.guard.OmeGuardService;
import cn.iocoder.yudao.module.ome.service.report.OmeReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 App - 守护与报表")
@RestController
@RequestMapping("/ome")
@Validated
public class AppOmeGuardController {

    @Resource
    private OmeGuardService guardService;
    @Resource
    private OmeReportService reportService;

    @GetMapping("/care/summary")
    @Operation(summary = "亲情守护结构化摘要，不下发视频")
    public CommonResult<Map<String, Object>> careSummary(@RequestParam(value = "homeId", required = false) Long homeId) {
        return success(guardService.careSummary(getLoginUserId(), homeId));
    }

    @GetMapping("/alerts")
    @Operation(summary = "安全/效期/亲情告警")
    public CommonResult<List<OmeAlertEventDO>> alerts(@RequestParam(value = "homeId", required = false) Long homeId,
                                                      @RequestParam(value = "since", required = false)
                                                      @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime since) {
        return success(guardService.listAlerts(getLoginUserId(), homeId, since));
    }

    @GetMapping("/reports/weekly")
    @Operation(summary = "饮食周报")
    public CommonResult<OmeReportDO> weekly(@RequestParam(value = "homeId", required = false) Long homeId) {
        return success(reportService.getLatest(getLoginUserId(), homeId, "weekly"));
    }

    @GetMapping("/reports/monthly")
    @Operation(summary = "浪费月报")
    public CommonResult<OmeReportDO> monthly(@RequestParam(value = "homeId", required = false) Long homeId) {
        return success(reportService.getLatest(getLoginUserId(), homeId, "monthly"));
    }
}

package cn.iocoder.yudao.module.ome.service.admin;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.member.dal.dataobject.user.MemberUserDO;
import cn.iocoder.yudao.module.member.dal.mysql.user.MemberUserMapper;
import cn.iocoder.yudao.module.ome.controller.admin.ops.vo.OmeAdminRegisterReqVO;
import cn.iocoder.yudao.module.ome.controller.admin.ops.vo.OmeAdminSettingSaveReqVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.clarify.OmeClarificationDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeDeviceDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeDeviceShadowDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeInstallCheckDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.guard.OmeAlertEventDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.home.OmeHomeDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.home.OmeHomeMemberDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.inventory.OmeInventoryBeliefDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.observation.OmeObservationDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.ops.*;
import cn.iocoder.yudao.module.ome.dal.dataobject.order.OmeOrderDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.session.OmeFridgeSessionDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.subscription.OmeSubscriptionDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.voice.OmeVoiceInteractionDO;
import cn.iocoder.yudao.module.ome.dal.mysql.clarify.OmeClarificationMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.device.OmeDeviceMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.device.OmeDeviceShadowMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.device.OmeInstallCheckMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.guard.OmeAlertEventMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.home.OmeHomeMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.home.OmeHomeMemberMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.inventory.OmeInventoryBeliefMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.observation.OmeObservationMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.ops.*;
import cn.iocoder.yudao.module.ome.dal.mysql.order.OmeOrderMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.session.OmeFridgeSessionMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.subscription.OmeSubscriptionMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.voice.OmeVoiceInteractionMapper;
import cn.iocoder.yudao.module.ome.service.device.OmeDeviceShadowService;
import cn.iocoder.yudao.module.system.controller.admin.auth.vo.AuthLoginRespVO;
import cn.iocoder.yudao.module.system.controller.admin.auth.vo.AuthRegisterReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.user.AdminUserDO;
import cn.iocoder.yudao.module.system.dal.mysql.user.AdminUserMapper;
import cn.iocoder.yudao.module.system.service.auth.AdminAuthService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.ome.enums.ErrorCodeConstants.*;

@Service
@Validated
public class OmeAdminServiceImpl implements OmeAdminService {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter DAY_FMT = DateTimeFormatter.ofPattern("MM-dd");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Resource private OmeHomeMapper homeMapper;
    @Resource private OmeHomeMemberMapper homeMemberMapper;
    @Resource private OmeDeviceMapper deviceMapper;
    @Resource private OmeDeviceShadowMapper shadowMapper;
    @Resource private OmeInstallCheckMapper installCheckMapper;
    @Resource private OmeAlertEventMapper alertEventMapper;
    @Resource private OmeFridgeSessionMapper sessionMapper;
    @Resource private OmeObservationMapper observationMapper;
    @Resource private OmeClarificationMapper clarificationMapper;
    @Resource private OmeInventoryBeliefMapper beliefMapper;
    @Resource private OmeVoiceInteractionMapper voiceMapper;
    @Resource private OmeOrderMapper orderMapper;
    @Resource private OmeSubscriptionMapper subscriptionMapper;
    @Resource private OmeCorrectionMapper correctionMapper;
    @Resource private OmeCloudQuotaMapper quotaMapper;
    @Resource private OmeFirmwareMapper firmwareMapper;
    @Resource private OmeTicketMapper ticketMapper;
    @Resource private OmePrivacyAuditMapper privacyAuditMapper;
    @Resource private OmeOpsLogMapper opsLogMapper;
    @Resource private OmeOpsSettingMapper opsSettingMapper;
    @Resource private OmePipelineJobMapper pipelineJobMapper;
    @Resource private OmePipelineDlqMapper pipelineDlqMapper;
    @Resource private OmePipelineStageMapper pipelineStageMapper;
    @Resource private MemberUserMapper memberUserMapper;
    @Resource private AdminUserMapper adminUserMapper;
    @Resource private AdminAuthService adminAuthService;
    @Resource private OmeDeviceShadowService shadowService;

    @Override
    public Map<String, Object> getSnapshot() {
        Context ctx = loadContext();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("devices", buildDevices(ctx));
        data.put("alerts", buildAlerts(ctx));
        data.put("users", buildUsers(ctx));
        data.put("families", buildFamilies(ctx));
        data.put("events", buildEvents(ctx));
        data.put("pending", buildPending(ctx));
        data.put("corrections", buildCorrections(ctx));
        data.put("quotas", buildQuotas(ctx));
        data.put("subscriptions", buildSubscriptions(ctx));
        data.put("orders", buildOrders(ctx));
        data.put("ota", buildOta());
        data.put("tickets", buildTickets(ctx));
        data.put("privacy", buildPrivacy());
        data.put("logs", buildLogs());
        data.put("sessions", buildSessions(ctx));
        data.put("shadows", buildShadows(ctx));
        data.put("installChecks", buildInstallChecks(ctx));
        data.put("beliefs", buildBeliefs(ctx));
        data.put("voices", buildVoices(ctx));
        data.put("pipeline", buildPipeline(ctx));
        data.put("staff", buildStaff());
        data.put("settings", getSettings());
        data.put("dashboard", getDashboard());
        return data;
    }

    @Override
    public Map<String, Object> getDashboard() {
        Context ctx = loadContext();
        List<Map<String, Object>> devices = buildDevices(ctx);
        List<Map<String, Object>> pending = buildPending(ctx);
        List<Map<String, Object>> alerts = buildAlerts(ctx);
        List<Map<String, Object>> quotas = buildQuotas(ctx);
        List<Map<String, Object>> subscriptions = buildSubscriptions(ctx);
        List<Map<String, Object>> orders = buildOrders(ctx);
        List<Map<String, Object>> tickets = buildTickets(ctx);
        List<Map<String, Object>> sessions = buildSessions(ctx);
        List<Map<String, Object>> voices = buildVoices(ctx);
        Map<String, Object> pipeline = buildPipeline(ctx);

        long online = devices.stream().filter(item -> Boolean.TRUE.equals(item.get("online"))).count();
        long pendingCount = pending.stream().filter(item -> !"已确认".equals(item.get("status"))).count();
        long alertCount = alerts.stream().filter(item -> !"已关闭".equals(item.get("status"))).count();
        double avgCost = quotas.isEmpty() ? 0D : quotas.stream()
                .mapToDouble(item -> ((Number) item.get("cost")).doubleValue()).average().orElse(0D);
        double commission = orders.stream().mapToDouble(item -> ((Number) item.get("commission")).doubleValue()).sum();
        long validSub = subscriptions.stream().filter(item -> "有效".equals(item.get("status"))).count();
        long openTickets = tickets.stream().filter(item -> !"已完成".equals(item.get("status"))).count();
        long abnormalSessions = sessions.stream()
                .filter(item -> String.valueOf(item.get("status")).matches("上传超时|失败")).count();

        Map<String, Object> dashboard = new LinkedHashMap<>();
        dashboard.put("onlineDevices", online);
        dashboard.put("deviceTotal", devices.size());
        dashboard.put("todayEvents", 1284);
        dashboard.put("silentRate", "71%");
        dashboard.put("pending", pendingCount);
        dashboard.put("alerts", alertCount);
        dashboard.put("avgCost", BigDecimal.valueOf(avgCost).setScale(1, RoundingMode.HALF_UP));
        dashboard.put("validSubscriptions", validSub);
        dashboard.put("commission", BigDecimal.valueOf(commission).setScale(1, RoundingMode.HALF_UP));
        dashboard.put("openTickets", openTickets);
        dashboard.put("todaySessions", sessions.size());
        dashboard.put("abnormalSessions", abnormalSessions);
        dashboard.put("todayVoices", voices.size());
        dashboard.put("pipelineQueue", pipeline.get("queue"));
        dashboard.put("model", pipeline.get("model"));
        dashboard.put("todoAlerts", alerts.stream()
                .filter(item -> !"已关闭".equals(item.get("status")))
                .limit(4)
                .toList());
        dashboard.put("weekBars", List.of(42, 55, 48, 63, 70, 66, 81));
        return dashboard;
    }

    @Override
    public Map<String, Object> getSettings() {
        OmeOpsSettingDO setting = getOrCreateSetting();
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("doorAlert", Boolean.TRUE.equals(setting.getDoorAlert()));
        map.put("powerAlert", Boolean.TRUE.equals(setting.getPowerAlert()));
        map.put("lensAlert", Boolean.TRUE.equals(setting.getLensAlert()));
        map.put("nightQuiet", Boolean.TRUE.equals(setting.getNightQuiet()));
        map.put("clipDelete", Boolean.TRUE.equals(setting.getClipDelete()));
        map.put("careSignalOnly", Boolean.TRUE.equals(setting.getCareSignalOnly()));
        return map;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSetting(OmeAdminSettingSaveReqVO reqVO) {
        OmeOpsSettingDO setting = getOrCreateSetting();
        boolean enabled = reqVO.getEnabled() != null ? reqVO.getEnabled()
                : !Boolean.TRUE.equals(readSetting(setting, reqVO.getKey()));
        OmeOpsSettingDO update = new OmeOpsSettingDO();
        update.setId(setting.getId());
        switch (reqVO.getKey()) {
            case "doorAlert" -> update.setDoorAlert(enabled);
            case "powerAlert" -> update.setPowerAlert(enabled);
            case "lensAlert" -> update.setLensAlert(enabled);
            case "nightQuiet" -> update.setNightQuiet(enabled);
            case "clipDelete" -> update.setClipDelete(enabled);
            case "careSignalOnly" -> update.setCareSignalOnly(enabled);
            default -> throw new IllegalArgumentException("未知设置项");
        }
        opsSettingMapper.updateById(update);
        addLog("更新系统设置", reqVO.getKey() + (enabled ? " 开启" : " 关闭"));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AuthLoginRespVO register(OmeAdminRegisterReqVO reqVO) {
        if (adminUserMapper.selectByUsername(reqVO.getUsername()) != null) {
            throw new IllegalArgumentException("该账号已存在");
        }
        if (StrUtil.isNotBlank(reqVO.getPhone()) && adminUserMapper.selectByMobile(reqVO.getPhone()) != null) {
            throw new IllegalArgumentException("该手机号已注册");
        }
        AuthRegisterReqVO registerReqVO = new AuthRegisterReqVO();
        registerReqVO.setUsername(reqVO.getUsername());
        registerReqVO.setNickname(reqVO.getName());
        registerReqVO.setPassword(reqVO.getPassword());
        AuthLoginRespVO respVO = adminAuthService.register(registerReqVO);
        AdminUserDO user = adminUserMapper.selectByUsername(reqVO.getUsername());
        if (user != null && StrUtil.isNotBlank(reqVO.getPhone())) {
            AdminUserDO update = new AdminUserDO();
            update.setId(user.getId());
            update.setMobile(reqVO.getPhone());
            update.setRemark(StrUtil.blankToDefault(reqVO.getRole(), "运营"));
            adminUserMapper.updateById(update);
        }
        addLog("注册运营账号", reqVO.getUsername());
        return respVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void closeAlert(String id) {
        OmeAlertEventDO alert = findAlert(id);
        OmeAlertEventDO update = new OmeAlertEventDO();
        update.setId(alert.getId());
        update.setStatus("已关闭");
        alertEventMapper.updateById(update);
        addLog("处理设备告警", StrUtil.blankToDefault(alert.getAlertNo(), id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void urgeClarification(String id) {
        OmeClarificationDO item = findClarification(id);
        OmeClarificationDO update = new OmeClarificationDO();
        update.setId(item.getId());
        update.setUrged(true);
        clarificationMapper.updateById(update);
        addLog("催办待确认", "PD-" + item.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reviewCorrection(String id) {
        OmeCorrectionDO item = correctionMapper.selectByCorrectionNo(id);
        if (item == null && StrUtil.isNumeric(id)) {
            item = correctionMapper.selectById(Long.valueOf(id));
        }
        if (item == null) {
            throw exception(CORRECTION_NOT_EXISTS);
        }
        OmeCorrectionDO update = new OmeCorrectionDO();
        update.setId(item.getId());
        update.setUsedStatus("已回流训练集");
        correctionMapper.updateById(update);
        addLog("审核纠错回流", item.getCorrectionNo());
    }

    @Override
    public void remindSubscription(String id) {
        OmeSubscriptionDO item = findSubscription(id);
        addLog("发送续费提醒", "SUB-" + item.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void verifyOrder(String id) {
        OmeOrderDO order = findOrder(id);
        if (!"待到货".equals(order.getVerifyStatus())) {
            throw new IllegalArgumentException("当前订单无需核销");
        }
        OmeOrderDO update = new OmeOrderDO();
        update.setId(order.getId());
        update.setVerifyStatus("已核销");
        update.setStatus("done");
        orderMapper.updateById(update);
        addLog("到货核销", order.getOrderNo());
    }

    @Override
    public void pushOta(String version) {
        OmeFirmwareDO firmware = firmwareMapper.selectByVersion(version);
        if (firmware == null) {
            throw exception(FIRMWARE_NOT_EXISTS);
        }
        addLog("推送固件", version);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void closeTicket(String id) {
        OmeTicketDO ticket = ticketMapper.selectByTicketNo(id);
        if (ticket == null && StrUtil.isNumeric(id)) {
            ticket = ticketMapper.selectById(Long.valueOf(id));
        }
        if (ticket == null) {
            throw exception(TICKET_NOT_EXISTS);
        }
        OmeTicketDO update = new OmeTicketDO();
        update.setId(ticket.getId());
        update.setStatus("已完成");
        ticketMapper.updateById(update);
        addLog("完成售后工单", ticket.getTicketNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void retrySession(String id) {
        OmeFridgeSessionDO session = sessionMapper.selectBySessionNo(id);
        if (session == null && StrUtil.isNumeric(id)) {
            session = sessionMapper.selectById(Long.valueOf(id));
        }
        if (session == null) {
            throw exception(SESSION_NOT_EXISTS);
        }
        OmeFridgeSessionDO update = new OmeFridgeSessionDO();
        update.setId(session.getId());
        update.setStatus("PROCESSING");
        update.setMediaStatus("已上传");
        update.setFailReason("");
        update.setModelVersion("vision-1.8.2");
        sessionMapper.updateById(update);
        addLog("补偿开门会话", session.getSessionNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void retryJob(String id) {
        OmePipelineJobDO job = pipelineJobMapper.selectByJobNo(id);
        if (job == null) {
            throw exception(PIPELINE_JOB_NOT_EXISTS);
        }
        OmePipelineJobDO update = new OmePipelineJobDO();
        update.setId(job.getId());
        update.setStatus("排队中");
        update.setStage("等待重试");
        pipelineJobMapper.updateById(update);
        addLog("重试识别任务", job.getJobNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void requeueDlq(String id) {
        OmePipelineDlqDO dlq = pipelineDlqMapper.selectByDlqNo(id);
        if (dlq == null) {
            throw exception(PIPELINE_DLQ_NOT_EXISTS);
        }
        pipelineDlqMapper.deleteById(dlq.getId());
        OmePipelineJobDO job = OmePipelineJobDO.builder()
                .jobNo("JOB-" + System.currentTimeMillis() % 100000)
                .sessionId(dlq.getSessionId())
                .sessionNo(dlq.getSessionNo())
                .homeId(dlq.getHomeId())
                .stage("等待重试")
                .status("排队中")
                .costText("—")
                .build();
        pipelineJobMapper.insert(job);
        addLog("死信重新入队", dlq.getDlqNo());
    }

    @Override
    public void recheckInstall(String deviceSn) {
        OmeDeviceDO device = deviceMapper.selectBySn(deviceSn);
        if (device == null && StrUtil.isNumeric(deviceSn)) {
            device = deviceMapper.selectById(Long.valueOf(deviceSn));
        }
        if (device == null) {
            throw exception(DEVICE_NOT_EXISTS);
        }
        shadowService.getOrCreateShadow(device.getId());
        addLog("发起安装自检", device.getSn());
    }

    private Context loadContext() {
        Context ctx = new Context();
        ctx.homes = homeMapper.selectList();
        ctx.homeMap = ctx.homes.stream().collect(Collectors.toMap(OmeHomeDO::getId, Function.identity(), (a, b) -> a));
        ctx.members = homeMemberMapper.selectList();
        ctx.devices = deviceMapper.selectList();
        ctx.deviceMap = ctx.devices.stream().collect(Collectors.toMap(OmeDeviceDO::getId, Function.identity(), (a, b) -> a));
        ctx.shadows = shadowMapper.selectList();
        ctx.sessions = sessionMapper.selectList();
        ctx.sessionMap = ctx.sessions.stream().collect(Collectors.toMap(OmeFridgeSessionDO::getId, Function.identity(), (a, b) -> a));
        ctx.users = memberUserMapper.selectList();
        ctx.userMap = ctx.users.stream().collect(Collectors.toMap(MemberUserDO::getId, Function.identity(), (a, b) -> a));
        ctx.subscriptions = subscriptionMapper.selectList();
        ctx.alerts = alertEventMapper.selectList();
        return ctx;
    }

    private List<Map<String, Object>> buildDevices(Context ctx) {
        Map<Long, Long> alertCount = ctx.alerts.stream()
                .filter(item -> item.getDeviceId() != null && !"已关闭".equals(item.getStatus()) && !"closed".equals(item.getStatus()))
                .collect(Collectors.groupingBy(OmeAlertEventDO::getDeviceId, Collectors.counting()));
        List<Map<String, Object>> list = new ArrayList<>();
        for (OmeDeviceDO device : ctx.devices) {
            OmeHomeDO home = ctx.homeMap.get(device.getHomeId());
            MemberUserDO owner = home == null ? null : ctx.userMap.get(home.getOwnerUserId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", StrUtil.blankToDefault(device.getSn(), String.valueOf(device.getId())));
            row.put("deviceId", device.getId());
            row.put("home", home == null ? "" : home.getName());
            row.put("user", displayName(owner));
            row.put("city", StrUtil.blankToDefault(device.getCity(), home == null ? "" : home.getCity()));
            row.put("online", Boolean.TRUE.equals(device.getOnline()));
            row.put("power", StrUtil.blankToDefault(device.getPowerLabel(), "USB 常供电"));
            row.put("wifi", StrUtil.blankToDefault(device.getWifi(), Boolean.TRUE.equals(device.getOnline()) ? "良好" : "离线"));
            row.put("lens", StrUtil.blankToDefault(device.getLens(), "洁净"));
            row.put("firmware", StrUtil.blankToDefault(device.getFirmware(), "—"));
            row.put("door", StrUtil.blankToDefault(device.getDoorLabel(), "未知"));
            row.put("lastEvent", formatTime(device.getLastEventAt()));
            row.put("fridge", StrUtil.blankToDefault(device.getFridgeName(), device.getName()));
            row.put("alerts", alertCount.getOrDefault(device.getId(), 0L));
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> buildAlerts(Context ctx) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (OmeAlertEventDO alert : ctx.alerts) {
            OmeHomeDO home = ctx.homeMap.get(alert.getHomeId());
            OmeDeviceDO device = alert.getDeviceId() == null ? null : ctx.deviceMap.get(alert.getDeviceId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", StrUtil.blankToDefault(alert.getAlertNo(), "AL-" + alert.getId()));
            row.put("device", device == null ? "" : StrUtil.blankToDefault(device.getSn(), String.valueOf(device.getId())));
            row.put("home", home == null ? "" : home.getName());
            row.put("type", displayAlertType(alert.getType()));
            row.put("level", displayAlertLevel(alert.getSeverity()));
            row.put("detail", StrUtil.blankToDefault(alert.getDetail(), alert.getType()));
            row.put("time", formatTime(alert.getCreateTime()));
            row.put("status", displayAlertStatus(alert.getStatus()));
            list.add(row);
        }
        list.sort(Comparator.comparing(item -> String.valueOf(item.get("id"))));
        return list;
    }

    private List<Map<String, Object>> buildUsers(Context ctx) {
        Map<Long, OmeHomeDO> ownerHome = ctx.homes.stream()
                .collect(Collectors.toMap(OmeHomeDO::getOwnerUserId, Function.identity(), (a, b) -> a));
        Map<Long, Long> deviceCount = ctx.devices.stream()
                .collect(Collectors.groupingBy(OmeDeviceDO::getHomeId, Collectors.counting()));
        Map<Long, OmeSubscriptionDO> subByUser = ctx.subscriptions.stream()
                .collect(Collectors.toMap(OmeSubscriptionDO::getUserId, Function.identity(), (a, b) -> a));
        List<Map<String, Object>> list = new ArrayList<>();
        for (OmeHomeDO home : ctx.homes) {
            MemberUserDO user = ctx.userMap.get(home.getOwnerUserId());
            if (user == null) {
                continue;
            }
            OmeSubscriptionDO sub = subByUser.get(user.getId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", "U" + user.getId());
            row.put("userId", user.getId());
            row.put("name", displayName(user));
            row.put("phone", user.getMobile());
            row.put("home", home.getName());
            row.put("devices", deviceCount.getOrDefault(home.getId(), 0L));
            row.put("plan", displayUserPlan(sub));
            row.put("status", user.getStatus() != null && user.getStatus() == 0 ? "正常" : "停用");
            row.put("last", formatTime(user.getLoginDate()));
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> buildFamilies(Context ctx) {
        Map<Long, Long> memberCount = ctx.members.stream()
                .collect(Collectors.groupingBy(OmeHomeMemberDO::getHomeId, Collectors.counting()));
        Map<Long, OmeDeviceDO> homeDevice = ctx.devices.stream()
                .collect(Collectors.toMap(OmeDeviceDO::getHomeId, Function.identity(), (a, b) -> a));
        List<Map<String, Object>> list = new ArrayList<>();
        for (OmeHomeDO home : ctx.homes) {
            MemberUserDO owner = ctx.userMap.get(home.getOwnerUserId());
            OmeDeviceDO device = homeDevice.get(home.getId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", "H-" + home.getId());
            row.put("homeId", home.getId());
            row.put("name", home.getName());
            row.put("owner", displayName(owner));
            row.put("members", memberCount.getOrDefault(home.getId(), 0L));
            row.put("city", StrUtil.blankToDefault(home.getCity(), ""));
            row.put("device", device == null ? "—" : StrUtil.blankToDefault(device.getSn(), String.valueOf(device.getId())));
            row.put("care", Boolean.TRUE.equals(home.getCareEnabled()) ? "已开启" : "未开启");
            row.put("updated", formatTime(home.getUpdateTime()));
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> buildEvents(Context ctx) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (OmeObservationDO item : observationMapper.selectList()) {
            OmeHomeDO home = ctx.homeMap.get(item.getHomeId());
            OmeDeviceDO device = ctx.deviceMap.get(item.getDeviceId());
            int conf = item.getConfidence() == null ? 0 : item.getConfidence();
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", "EV-" + item.getId());
            row.put("device", device == null ? "" : device.getSn());
            row.put("home", home == null ? "" : home.getName());
            row.put("item", StrUtil.blankToDefault(item.getDisplayName(), item.getName()));
            row.put("conf", conf);
            row.put("tier", confidenceTier(conf));
            row.put("time", formatTime(item.getCreateTime()));
            row.put("clip", StrUtil.blankToDefault(item.getClipStatus(), "识别后已删除"));
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> buildPending(Context ctx) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (OmeClarificationDO item : clarificationMapper.selectList()) {
            if (!"pending".equals(item.getStatus())) {
                continue;
            }
            OmeHomeDO home = ctx.homeMap.get(item.getHomeId());
            OmeDeviceDO device = item.getDeviceId() == null ? null : ctx.deviceMap.get(item.getDeviceId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", "PD-" + item.getId());
            row.put("home", home == null ? "" : home.getName());
            row.put("device", device == null ? "" : device.getSn());
            row.put("putAt", formatTime(item.getCreateTime()));
            row.put("guess", StrUtil.blankToDefault(item.getGuess(), item.getQuestion()));
            row.put("candidates", StrUtil.blankToDefault(item.getCandidates(), item.getOptionsJson()));
            row.put("conf", item.getConfidence() == null ? 0 : item.getConfidence());
            row.put("wait", waitText(item.getCreateTime()));
            row.put("status", Boolean.TRUE.equals(item.getUrged()) ? "已催办" : "待用户确认");
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> buildCorrections(Context ctx) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (OmeCorrectionDO item : correctionMapper.selectList()) {
            OmeHomeDO home = ctx.homeMap.get(item.getHomeId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", item.getCorrectionNo());
            row.put("home", home == null ? "" : home.getName());
            row.put("from", item.getFromName());
            row.put("to", item.getToName());
            row.put("source", item.getSource());
            row.put("time", formatTime(item.getCreateTime()));
            row.put("used", item.getUsedStatus());
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> buildQuotas(Context ctx) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (OmeCloudQuotaDO item : quotaMapper.selectList()) {
            OmeHomeDO home = ctx.homeMap.get(item.getHomeId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("home", home == null ? "" : home.getName());
            row.put("homeId", item.getHomeId());
            row.put("recog", nvl(item.getRecogUsed()));
            row.put("recogLimit", nvl(item.getRecogLimit(), 60));
            row.put("asr", nvl(item.getAsrUsed()));
            row.put("asrLimit", nvl(item.getAsrLimit(), 60));
            row.put("recipe", nvl(item.getRecipeUsed()));
            row.put("recipeLimit", nvl(item.getRecipeLimit(), 25));
            row.put("cost", item.getCost() == null ? 0D : item.getCost().doubleValue());
            row.put("degrade", Boolean.TRUE.equals(item.getDegrade()));
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> buildSubscriptions(Context ctx) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (OmeSubscriptionDO item : ctx.subscriptions) {
            OmeHomeDO home = item.getHomeId() == null ? null : ctx.homeMap.get(item.getHomeId());
            MemberUserDO user = ctx.userMap.get(item.getUserId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", "SUB-" + item.getId());
            row.put("home", home == null ? "" : home.getName());
            row.put("user", displayName(user));
            row.put("plan", item.getPlanName());
            row.put("price", StrUtil.blankToDefault(item.getPriceText(), ""));
            row.put("expire", item.getEndTime() == null ? "" : item.getEndTime().toLocalDate().format(DATE_FMT));
            row.put("status", displaySubStatus(item));
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> buildOrders(Context ctx) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (OmeOrderDO item : orderMapper.selectList()) {
            OmeHomeDO home = item.getHomeId() == null ? null : ctx.homeMap.get(item.getHomeId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", item.getOrderNo());
            row.put("home", home == null ? "" : home.getName());
            row.put("channel", StrUtil.blankToDefault(item.getChannel(), item.getPlatform()));
            row.put("items", StrUtil.blankToDefault(item.getItemsText(), ""));
            row.put("amount", item.getAmount() == null ? 0D : item.getAmount().doubleValue());
            row.put("commission", item.getCommission() == null ? 0D : item.getCommission().doubleValue());
            row.put("jump", StrUtil.blankToDefault(item.getJumpStatus(), ""));
            row.put("verify", StrUtil.blankToDefault(item.getVerifyStatus(), ""));
            row.put("time", formatTime(item.getCreateTime()));
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> buildOta() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (OmeFirmwareDO item : firmwareMapper.selectList()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("version", item.getVersion());
            row.put("note", item.getNote());
            row.put("coverage", item.getCoverage());
            row.put("status", item.getStatus());
            row.put("time", item.getPublishedAt() == null ? "" : item.getPublishedAt().format(DATE_FMT));
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> buildTickets(Context ctx) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (OmeTicketDO item : ticketMapper.selectList()) {
            OmeHomeDO home = ctx.homeMap.get(item.getHomeId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", item.getTicketNo());
            row.put("home", home == null ? "" : home.getName());
            row.put("type", item.getType());
            row.put("detail", item.getDetail());
            row.put("status", item.getStatus());
            row.put("time", formatTime(item.getCreateTime()));
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> buildPrivacy() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (OmePrivacyAuditDO item : privacyAuditMapper.selectList()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", item.getAuditNo());
            row.put("action", item.getAction());
            row.put("target", item.getTarget());
            row.put("result", item.getResult());
            row.put("time", formatTime(item.getCreateTime()));
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> buildLogs() {
        List<OmeOpsLogDO> logs = opsLogMapper.selectList(new LambdaQueryWrapper<OmeOpsLogDO>()
                .orderByDesc(OmeOpsLogDO::getId));
        List<Map<String, Object>> list = new ArrayList<>();
        for (OmeOpsLogDO item : logs) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("time", formatTime(item.getCreateTime()));
            row.put("actor", item.getActor());
            row.put("action", item.getAction());
            row.put("detail", item.getDetail());
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> buildSessions(Context ctx) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (OmeFridgeSessionDO item : ctx.sessions) {
            OmeHomeDO home = ctx.homeMap.get(item.getHomeId());
            OmeDeviceDO device = ctx.deviceMap.get(item.getDeviceId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", item.getSessionNo());
            row.put("device", device == null ? "" : device.getSn());
            row.put("home", home == null ? "" : home.getName());
            row.put("zone", displayZone(item.getZone()));
            row.put("openedAt", formatTime(item.getOpenedAt()));
            row.put("closedAt", item.getClosedAt() == null ? "—" : formatTime(item.getClosedAt()));
            row.put("duration", durationText(item.getOpenedAt(), item.getClosedAt()));
            row.put("status", displaySessionStatus(item.getStatus()));
            row.put("media", StrUtil.blankToDefault(item.getMediaStatus(), "—"));
            row.put("observations", item.getObservationCount() == null ? 0 : item.getObservationCount());
            row.put("model", StrUtil.blankToDefault(item.getModelVersion(), "—"));
            row.put("fail", StrUtil.blankToDefault(item.getFailReason(), ""));
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> buildShadows(Context ctx) {
        Map<Long, OmeDeviceShadowDO> shadowMap = ctx.shadows.stream()
                .collect(Collectors.toMap(OmeDeviceShadowDO::getDeviceId, Function.identity(), (a, b) -> a));
        List<Map<String, Object>> list = new ArrayList<>();
        for (OmeDeviceDO device : ctx.devices) {
            OmeDeviceShadowDO shadow = shadowMap.get(device.getId());
            OmeHomeDO home = ctx.homeMap.get(device.getHomeId());
            OmeFridgeSessionDO lastSession = shadow == null || shadow.getLastSessionId() == null
                    ? null : ctx.sessionMap.get(shadow.getLastSessionId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("device", StrUtil.blankToDefault(device.getSn(), String.valueOf(device.getId())));
            row.put("home", home == null ? "" : home.getName());
            row.put("online", shadow != null ? Boolean.TRUE.equals(shadow.getOnline()) : Boolean.TRUE.equals(device.getOnline()));
            row.put("door", StrUtil.blankToDefault(device.getDoorLabel(), displayDoor(shadow == null ? null : shadow.getDoorState())));
            row.put("tof", shadow == null || shadow.getTofCm() == null ? "—" : shadow.getTofCm() + " cm");
            row.put("install", shadow == null ? "待检测" : StrUtil.blankToDefault(shadow.getInstallLabel(), displayInstall(shadow.getInstallStatus())));
            row.put("power", StrUtil.blankToDefault(device.getPowerLabel(), "USB 常供电"));
            row.put("battery", shadow == null || shadow.getBattery() == null ? "—" : shadow.getBattery() + "%");
            row.put("heartbeat", shadow == null ? "—" : formatTime(shadow.getLastHeartbeatAt()));
            row.put("storage", shadow == null || shadow.getStoragePct() == null ? "—" : shadow.getStoragePct() + "%");
            row.put("camera", shadow == null ? "未知" : StrUtil.blankToDefault(shadow.getCameraStatus(), "正常"));
            row.put("mic", shadow == null ? "未知" : StrUtil.blankToDefault(shadow.getMicStatus(), "正常"));
            row.put("speaker", shadow == null ? "未知" : StrUtil.blankToDefault(shadow.getSpeakerStatus(), "正常"));
            row.put("lastSession", lastSession == null ? "—" : lastSession.getSessionNo());
            row.put("version", shadow == null || shadow.getVersion() == null ? 0 : shadow.getVersion());
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> buildInstallChecks(Context ctx) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (OmeInstallCheckDO item : installCheckMapper.selectList()) {
            OmeDeviceDO device = ctx.deviceMap.get(item.getDeviceId());
            OmeHomeDO home = device == null ? null : ctx.homeMap.get(device.getHomeId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", "IC-" + item.getId());
            row.put("device", device == null ? "" : device.getSn());
            row.put("home", home == null ? "" : home.getName());
            row.put("camera", Boolean.TRUE.equals(item.getCameraOk()));
            row.put("tof", Boolean.TRUE.equals(item.getTofOk()));
            row.put("mic", Boolean.TRUE.equals(item.getMicOk()));
            row.put("speaker", Boolean.TRUE.equals(item.getSpeakerOk()));
            row.put("network", Boolean.TRUE.equals(item.getNetworkOk()));
            row.put("result", StrUtil.blankToDefault(item.getResultLabel(), Boolean.TRUE.equals(item.getCameraOk()) ? "通过" : "未通过"));
            row.put("note", StrUtil.blankToDefault(item.getNote(), ""));
            row.put("time", formatTime(item.getCreateTime()));
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> buildBeliefs(Context ctx) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (OmeInventoryBeliefDO item : beliefMapper.selectList()) {
            OmeHomeDO home = ctx.homeMap.get(item.getHomeId());
            OmeFridgeSessionDO session = item.getLastSeenSessionId() == null ? null : ctx.sessionMap.get(item.getLastSeenSessionId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", "BL-" + String.format("%02d", item.getId()));
            row.put("home", home == null ? "" : home.getName());
            row.put("zone", displayZone(item.getZone()));
            row.put("category", item.getCategory());
            row.put("name", item.getName());
            row.put("qty", qtyText(item));
            row.put("conf", item.getConfidence());
            row.put("added", formatTime(item.getAddedAt()));
            row.put("expire", item.getExpireAt() == null ? "待确认" : item.getExpireAt().format(DAY_FMT));
            row.put("lastSeen", formatTime(item.getLastSeenAt()));
            row.put("session", session == null ? "—" : session.getSessionNo());
            row.put("status", "pending_confirm".equals(item.getStatus()) ? "待确认" : "有效");
            row.put("source", displayBeliefSource(item.getSource()));
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> buildVoices(Context ctx) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (OmeVoiceInteractionDO item : voiceMapper.selectList()) {
            OmeHomeDO home = ctx.homeMap.get(item.getHomeId());
            OmeDeviceDO device = item.getDeviceId() == null ? null : ctx.deviceMap.get(item.getDeviceId());
            OmeFridgeSessionDO session = item.getSessionId() == null ? null : ctx.sessionMap.get(item.getSessionId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", "VI-" + item.getId());
            row.put("home", home == null ? "" : home.getName());
            row.put("device", device == null ? "" : device.getSn());
            row.put("session", session == null ? "—" : session.getSessionNo());
            row.put("asr", item.getAsrText());
            row.put("intent", item.getIntent());
            row.put("tools", joinTools(item.getToolsJson()));
            row.put("reply", item.getResponseText());
            row.put("latency", item.getLatencyMs());
            row.put("confirm", StrUtil.blankToDefault(item.getConfirmText(), Boolean.TRUE.equals(item.getConfirmed()) ? "已确认" : "待用户确认"));
            row.put("result", StrUtil.blankToDefault(item.getResultText(), ""));
            row.put("time", formatTime(item.getCreateTime()));
            list.add(row);
        }
        return list;
    }

    private Map<String, Object> buildPipeline(Context ctx) {
        List<OmePipelineJobDO> jobs = pipelineJobMapper.selectList();
        List<OmePipelineDlqDO> dead = pipelineDlqMapper.selectList();
        long queue = jobs.stream().filter(item -> "排队中".equals(item.getStatus()) || "处理中".equals(item.getStatus())).count();
        long retry = jobs.stream().filter(item -> "失败待重试".equals(item.getStatus())).count();
        Map<String, Object> pipeline = new LinkedHashMap<>();
        pipeline.put("model", "vision-1.8.2");
        pipeline.put("asr", "asr-2.1.0");
        pipeline.put("queue", queue);
        pipeline.put("avg", "4.2 秒");
        pipeline.put("retry", retry);
        pipeline.put("dlq", dead.size());
        pipeline.put("timeout", retry);
        List<Map<String, Object>> stages = new ArrayList<>();
        pipelineStageMapper.selectList().stream()
                .sorted(Comparator.comparing(item -> item.getSort() == null ? 0 : item.getSort()))
                .forEach(item -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("name", item.getName());
                    row.put("ok", item.getOkCount());
                    row.put("fail", item.getFailCount());
                    row.put("note", item.getNote());
                    stages.add(row);
                });
        pipeline.put("stages", stages);
        List<Map<String, Object>> jobRows = new ArrayList<>();
        for (OmePipelineJobDO item : jobs) {
            OmeHomeDO home = item.getHomeId() == null ? null : ctx.homeMap.get(item.getHomeId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", item.getJobNo());
            row.put("session", item.getSessionNo());
            row.put("home", home == null ? "" : home.getName());
            row.put("stage", item.getStage());
            row.put("status", item.getStatus());
            row.put("model", StrUtil.blankToDefault(item.getModelVersion(), "—"));
            row.put("cost", StrUtil.blankToDefault(item.getCostText(), "—"));
            row.put("time", formatTime(item.getCreateTime()));
            jobRows.add(row);
        }
        pipeline.put("jobs", jobRows);
        List<Map<String, Object>> deadRows = new ArrayList<>();
        for (OmePipelineDlqDO item : dead) {
            OmeHomeDO home = item.getHomeId() == null ? null : ctx.homeMap.get(item.getHomeId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", item.getDlqNo());
            row.put("session", item.getSessionNo());
            row.put("home", home == null ? "" : home.getName());
            row.put("reason", item.getReason());
            row.put("retry", item.getRetryCount());
            row.put("time", formatTime(item.getCreateTime()));
            deadRows.add(row);
        }
        pipeline.put("dead", deadRows);
        return pipeline;
    }

    private List<Map<String, Object>> buildStaff() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (AdminUserDO user : adminUserMapper.selectList()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("username", user.getUsername());
            row.put("name", StrUtil.blankToDefault(user.getNickname(), user.getUsername()));
            row.put("phone", StrUtil.blankToDefault(user.getMobile(), ""));
            row.put("role", StrUtil.blankToDefault(user.getRemark(), user.getId() != null && user.getId() == 1L ? "超级管理员" : "运营"));
            row.put("createdAt", formatTime(user.getCreateTime()));
            list.add(row);
        }
        return list;
    }

    private OmeOpsSettingDO getOrCreateSetting() {
        List<OmeOpsSettingDO> list = opsSettingMapper.selectList();
        if (CollUtil.isNotEmpty(list)) {
            return list.get(0);
        }
        OmeOpsSettingDO setting = OmeOpsSettingDO.builder()
                .doorAlert(true).powerAlert(true).lensAlert(true)
                .nightQuiet(true).clipDelete(true).careSignalOnly(true)
                .build();
        opsSettingMapper.insert(setting);
        return setting;
    }

    private Boolean readSetting(OmeOpsSettingDO setting, String key) {
        return switch (key) {
            case "doorAlert" -> setting.getDoorAlert();
            case "powerAlert" -> setting.getPowerAlert();
            case "lensAlert" -> setting.getLensAlert();
            case "nightQuiet" -> setting.getNightQuiet();
            case "clipDelete" -> setting.getClipDelete();
            case "careSignalOnly" -> setting.getCareSignalOnly();
            default -> false;
        };
    }

    private void addLog(String action, String detail) {
        String actor = StrUtil.blankToDefault(SecurityFrameworkUtils.getLoginUserNickname(), "系统管理员");
        opsLogMapper.insert(OmeOpsLogDO.builder().actor(actor).action(action).detail(detail).build());
    }

    private OmeAlertEventDO findAlert(String id) {
        OmeAlertEventDO alert = alertEventMapper.selectByAlertNo(id);
        if (alert == null && StrUtil.isNumeric(id)) {
            alert = alertEventMapper.selectById(Long.valueOf(id));
        }
        if (alert == null) {
            throw exception(ALERT_NOT_EXISTS);
        }
        return alert;
    }

    private OmeClarificationDO findClarification(String id) {
        String raw = StrUtil.removePrefix(id, "PD-");
        OmeClarificationDO item = StrUtil.isNumeric(raw) ? clarificationMapper.selectById(Long.valueOf(raw)) : null;
        if (item == null) {
            throw exception(CLARIFICATION_NOT_EXISTS);
        }
        return item;
    }

    private OmeSubscriptionDO findSubscription(String id) {
        String raw = StrUtil.removePrefix(id, "SUB-");
        OmeSubscriptionDO item = StrUtil.isNumeric(raw) ? subscriptionMapper.selectById(Long.valueOf(raw)) : null;
        if (item == null) {
            throw exception(SUBSCRIPTION_NOT_EXISTS);
        }
        return item;
    }

    private OmeOrderDO findOrder(String id) {
        OmeOrderDO order = orderMapper.selectByOrderNo(id);
        if (order == null && StrUtil.isNumeric(id)) {
            order = orderMapper.selectById(Long.valueOf(id));
        }
        if (order == null) {
            throw exception(ORDER_NOT_EXISTS);
        }
        return order;
    }

    private String displayName(MemberUserDO user) {
        if (user == null) {
            return "";
        }
        return StrUtil.blankToDefault(user.getName(), StrUtil.blankToDefault(user.getNickname(), user.getMobile()));
    }

    private String displayUserPlan(OmeSubscriptionDO sub) {
        if (sub == null) {
            return "未订阅";
        }
        if ("renew".equals(sub.getStatus()) || (sub.getEndTime() != null && sub.getEndTime().isBefore(LocalDateTime.now().plusDays(7)))) {
            return "待续费";
        }
        if ("cloud_year".equals(sub.getPlanCode())) {
            return "已订阅";
        }
        return StrUtil.blankToDefault(sub.getPlanName(), "首年含云");
    }

    private String displaySubStatus(OmeSubscriptionDO item) {
        if ("renew".equals(item.getStatus())) {
            return "待续费";
        }
        if (item.getEndTime() != null && item.getEndTime().toLocalDate().isBefore(LocalDate.now().plusDays(7))) {
            return "待续费";
        }
        return "有效";
    }

    private String displayAlertType(String type) {
        if (type == null) {
            return "";
        }
        return switch (type) {
            case "door_open_timeout" -> "忘关门";
            case "offline" -> "停电";
            case "abnormal_open" -> "异常开门";
            default -> type;
        };
    }

    private String displayAlertLevel(String severity) {
        if (severity == null) {
            return "中";
        }
        return switch (severity) {
            case "critical", "高" -> "高";
            case "warn", "中" -> "中";
            case "info", "低" -> "低";
            default -> severity;
        };
    }

    private String displayAlertStatus(String status) {
        if (status == null) {
            return "待处理";
        }
        return switch (status) {
            case "open" -> "待处理";
            case "acked" -> "处理中";
            case "closed" -> "已关闭";
            default -> status;
        };
    }

    private String displaySessionStatus(String status) {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case "CAPTURING" -> "采集中";
            case "UPLOADING" -> "上传中";
            case "PROCESSING" -> "处理中";
            case "DONE" -> "已完成";
            case "UPLOAD_TIMEOUT" -> "上传超时";
            case "FAILED" -> "失败";
            default -> status;
        };
    }

    private String displayZone(String zone) {
        if ("cold_back".equals(zone)) {
            return "冷藏后区";
        }
        if ("freezer".equals(zone)) {
            return "冷冻区";
        }
        return "冷藏前区";
    }

    private String displayDoor(String doorState) {
        if ("open".equals(doorState)) {
            return "开启";
        }
        if ("closed".equals(doorState)) {
            return "已关闭";
        }
        return "未知";
    }

    private String displayInstall(String status) {
        if ("ok".equals(status)) {
            return "已通过";
        }
        if ("fail".equals(status)) {
            return "未通过";
        }
        return "需复检";
    }

    private String displayBeliefSource(String source) {
        if (source == null) {
            return "视觉识别";
        }
        return switch (source) {
            case "voice" -> "语音确认";
            case "user" -> "用户补录";
            case "order_delivery" -> "到货核销";
            default -> "视觉识别";
        };
    }

    private String confidenceTier(int conf) {
        if (conf > 90) {
            return "高置信静默入库";
        }
        if (conf >= 60) {
            return "中置信开口确认";
        }
        return "低置信待确认";
    }

    private String qtyText(OmeInventoryBeliefDO item) {
        String unit = StrUtil.blankToDefault(item.getUnit(), "");
        if (item.getQuantityMin() == null && item.getQuantityMax() == null) {
            return "—";
        }
        String min = item.getQuantityMin() == null ? "?" : item.getQuantityMin().stripTrailingZeros().toPlainString();
        String max = item.getQuantityMax() == null ? min : item.getQuantityMax().stripTrailingZeros().toPlainString();
        if (min.equals(max)) {
            return min + " " + unit;
        }
        return min + "~" + max + " " + unit;
    }

    private String joinTools(String toolsJson) {
        if (StrUtil.isBlank(toolsJson)) {
            return "";
        }
        try {
            List<String> tools = JsonUtils.parseArray(toolsJson, String.class);
            return tools == null ? toolsJson : String.join(", ", tools);
        } catch (Exception ignored) {
            return toolsJson.replace("[", "").replace("]", "").replace("\"", "");
        }
    }

    private String formatTime(LocalDateTime time) {
        return time == null ? "—" : time.format(TIME_FMT);
    }

    private String waitText(LocalDateTime time) {
        if (time == null) {
            return "—";
        }
        long minutes = Math.max(1, Duration.between(time, LocalDateTime.now()).toMinutes());
        if (minutes < 60) {
            return minutes + " 分钟";
        }
        return (minutes / 60) + " 小时";
    }

    private String durationText(LocalDateTime openedAt, LocalDateTime closedAt) {
        if (openedAt == null) {
            return "—";
        }
        if (closedAt == null) {
            return "进行中";
        }
        return Duration.between(openedAt, closedAt).getSeconds() + " 秒";
    }

    private int nvl(Integer value) {
        return value == null ? 0 : value;
    }

    private int nvl(Integer value, int fallback) {
        return value == null ? fallback : value;
    }

    private static class Context {
        private List<OmeHomeDO> homes;
        private Map<Long, OmeHomeDO> homeMap;
        private List<OmeHomeMemberDO> members;
        private List<OmeDeviceDO> devices;
        private Map<Long, OmeDeviceDO> deviceMap;
        private List<OmeDeviceShadowDO> shadows;
        private List<OmeFridgeSessionDO> sessions;
        private Map<Long, OmeFridgeSessionDO> sessionMap;
        private List<MemberUserDO> users;
        private Map<Long, MemberUserDO> userMap;
        private List<OmeSubscriptionDO> subscriptions;
        private List<OmeAlertEventDO> alerts;
    }
}

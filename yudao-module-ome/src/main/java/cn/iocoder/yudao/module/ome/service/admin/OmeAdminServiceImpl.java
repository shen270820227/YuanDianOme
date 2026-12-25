package cn.iocoder.yudao.module.ome.service.admin;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.framework.common.biz.system.oauth2.OAuth2TokenCommonApi;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.security.core.service.SecurityFrameworkService;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.member.controller.admin.user.vo.MemberUserUpdateReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.user.MemberUserDO;
import cn.iocoder.yudao.module.member.dal.mysql.user.MemberUserMapper;
import cn.iocoder.yudao.module.member.service.user.MemberUserService;
import cn.iocoder.yudao.module.ome.controller.admin.ops.vo.OmeAdminDeviceUpdateReqVO;
import cn.iocoder.yudao.module.ome.controller.admin.ops.vo.OmeAdminRegisterReqVO;
import cn.iocoder.yudao.module.ome.controller.admin.ops.vo.OmeAdminSettingSaveReqVO;
import cn.iocoder.yudao.module.ome.controller.admin.ops.vo.OmeAdminUserUpdateReqVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.clarify.OmeClarificationDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeDeviceDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeDeviceSettingDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeDeviceShadowDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeInstallCheckDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.fridge.OmeFridgeModelDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.guard.OmeAlertEventDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.home.OmeHomeDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.home.OmeHomeMemberDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.inventory.OmeInventoryBeliefDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.media.OmeMediaAssetDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.message.OmeMessageDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.observation.OmeObservationDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.ops.*;
import cn.iocoder.yudao.module.ome.dal.dataobject.order.OmeCouponDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.order.OmeOrderDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.order.OmeOrderItemDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.report.OmeReportDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.session.OmeFridgeSessionDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.setting.OmeUserSettingDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.commerce.OmeShoppingItemDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.commerce.OmeShoppingListDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.subscription.OmeEntitlementDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.subscription.OmeSubscriptionDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.subscription.OmeSubscriptionItemDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.voice.OmeVoiceInteractionDO;
import cn.iocoder.yudao.module.ome.dal.mysql.clarify.OmeClarificationMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.commerce.OmeShoppingItemMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.commerce.OmeShoppingListMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.device.OmeDeviceMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.device.OmeDeviceSettingMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.device.OmeDeviceShadowMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.device.OmeInstallCheckMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.fridge.OmeFridgeModelMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.guard.OmeAlertEventMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.home.OmeHomeMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.home.OmeHomeMemberMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.inventory.OmeInventoryBeliefMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.media.OmeMediaAssetMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.message.OmeMessageMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.observation.OmeObservationMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.ops.*;
import cn.iocoder.yudao.module.ome.dal.mysql.order.OmeCouponMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.order.OmeOrderItemMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.order.OmeOrderMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.report.OmeReportMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.session.OmeFridgeSessionMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.setting.OmeUserSettingMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.subscription.OmeEntitlementMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.subscription.OmeSubscriptionItemMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.subscription.OmeSubscriptionMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.voice.OmeVoiceInteractionMapper;
import cn.iocoder.yudao.module.ome.enums.OmeAdminPermissions;
import cn.iocoder.yudao.module.ome.framework.config.OmeProperties;
import cn.iocoder.yudao.module.ome.service.device.OmeDeviceShadowService;
import cn.iocoder.yudao.module.ome.service.device.OmeDeviceReleaseService;
import cn.iocoder.yudao.module.ome.service.guard.OmeAlertService;
import cn.iocoder.yudao.module.ome.service.subscription.SubscriptionPlanCatalog;
import cn.iocoder.yudao.module.system.controller.admin.auth.vo.AuthLoginRespVO;
import cn.iocoder.yudao.module.system.controller.admin.auth.vo.AuthRegisterReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.permission.RoleDO;
import cn.iocoder.yudao.module.system.dal.dataobject.social.SocialUserBindDO;
import cn.iocoder.yudao.module.system.dal.dataobject.user.AdminUserDO;
import cn.iocoder.yudao.module.system.dal.mysql.social.SocialUserBindMapper;
import cn.iocoder.yudao.module.system.dal.mysql.user.AdminUserMapper;
import cn.iocoder.yudao.module.system.service.auth.AdminAuthService;
import cn.iocoder.yudao.module.system.service.permission.PermissionService;
import cn.iocoder.yudao.module.system.service.permission.RoleService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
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
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.USER_NOT_EXISTS;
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
    @Resource private OmeDeviceReleaseService deviceReleaseService;
    @Resource private OmeDeviceSettingMapper deviceSettingMapper;
    @Resource private OmeInstallCheckMapper installCheckMapper;
    @Resource private OmeAlertEventMapper alertEventMapper;
    @Resource private OmeFridgeSessionMapper sessionMapper;
    @Resource private OmeObservationMapper observationMapper;
    @Resource private OmeClarificationMapper clarificationMapper;
    @Resource private OmeInventoryBeliefMapper beliefMapper;
    @Resource private OmeVoiceInteractionMapper voiceMapper;
    @Resource private OmeOrderMapper orderMapper;
    @Resource private OmeSubscriptionMapper subscriptionMapper;
    @Resource private OmeSubscriptionItemMapper subscriptionItemMapper;
    @Resource private OmeCorrectionMapper correctionMapper;
    @Resource private OmeCloudQuotaMapper quotaMapper;
    @Resource private OmeFirmwareMapper firmwareMapper;
    @Resource private OmeTicketMapper ticketMapper;
    @Resource private OmePrivacyAuditMapper privacyAuditMapper;
    @Resource private OmeOpsLogMapper opsLogMapper;
    @Resource private OmeOpsSettingService opsSettingService;
    @Resource private OmeAlertService alertService;
    @Resource private OmeProperties omeProperties;
    @Resource private OmePipelineJobMapper pipelineJobMapper;
    @Resource private OmePipelineDlqMapper pipelineDlqMapper;
    @Resource private OmePipelineStageMapper pipelineStageMapper;
    @Resource private OmeFridgeModelMapper fridgeModelMapper;
    @Resource private OmeOrderItemMapper orderItemMapper;
    @Resource private OmeEntitlementMapper entitlementMapper;
    @Resource private OmeMediaAssetMapper mediaAssetMapper;
    @Resource private OmeMessageMapper messageMapper;
    @Resource private OmeCouponMapper couponMapper;
    @Resource private OmeUserSettingMapper userSettingMapper;
    @Resource private OmeReportMapper reportMapper;
    @Resource private OmeShoppingListMapper shoppingListMapper;
    @Resource private OmeShoppingItemMapper shoppingItemMapper;
    @Resource private MemberUserMapper memberUserMapper;
    @Resource private MemberUserService memberUserService;
    @Resource private SocialUserBindMapper socialUserBindMapper;
    @Resource private OAuth2TokenCommonApi oauth2TokenCommonApi;
    @Resource private AdminUserMapper adminUserMapper;
    @Resource private AdminAuthService adminAuthService;
    @Resource private OmeDeviceShadowService shadowService;
    @Resource private OmeAdminRbacService rbacService;
    @Resource private RoleService roleService;
    @Resource private PermissionService permissionService;
    @Resource private SecurityFrameworkService securityFrameworkService;

    @Override
    public Map<String, Object> getSnapshot() {
        Context ctx = loadContext();
        Map<String, Object> data = new LinkedHashMap<>();
        // 按当前账号权限裁剪快照，无权限的模块返回空数据，避免越权读取
        data.put("devices", hasPerm(OmeAdminPermissions.DEVICE_QUERY) ? buildDevices(ctx) : List.of());
        data.put("alerts", hasPerm(OmeAdminPermissions.ALERT_QUERY) ? buildAlerts(ctx) : List.of());
        data.put("users", hasPerm(OmeAdminPermissions.USER_QUERY) ? buildUsers(ctx) : List.of());
        data.put("families", hasPerm(OmeAdminPermissions.HOME_QUERY) ? buildFamilies(ctx) : List.of());
        data.put("events", hasPerm(OmeAdminPermissions.EVENT_QUERY) ? buildEvents(ctx) : List.of());
        data.put("pending", hasPerm(OmeAdminPermissions.CLARIFICATION_QUERY) ? buildPending(ctx) : List.of());
        data.put("corrections", hasPerm(OmeAdminPermissions.CORRECTION_QUERY) ? buildCorrections(ctx) : List.of());
        data.put("quotas", hasPerm(OmeAdminPermissions.QUOTA_QUERY) ? buildQuotas(ctx) : List.of());
        data.put("subscriptions", hasPerm(OmeAdminPermissions.SUBSCRIPTION_QUERY) ? buildSubscriptions(ctx) : List.of());
        data.put("orders", hasPerm(OmeAdminPermissions.ORDER_QUERY) ? buildOrders(ctx) : List.of());
        data.put("ota", hasPerm(OmeAdminPermissions.OTA_QUERY) ? buildOta() : List.of());
        data.put("tickets", hasPerm(OmeAdminPermissions.TICKET_QUERY) ? buildTickets(ctx) : List.of());
        data.put("privacy", hasPerm(OmeAdminPermissions.PRIVACY_QUERY) ? buildPrivacy() : List.of());
        data.put("logs", hasPerm(OmeAdminPermissions.LOG_QUERY) ? buildLogs() : List.of());
        data.put("sessions", hasPerm(OmeAdminPermissions.SESSION_QUERY) ? buildSessions(ctx) : List.of());
        data.put("shadows", hasPerm(OmeAdminPermissions.SHADOW_QUERY) ? buildShadows(ctx) : List.of());
        data.put("installChecks", hasPerm(OmeAdminPermissions.SHADOW_QUERY) ? buildInstallChecks(ctx) : List.of());
        data.put("beliefs", hasPerm(OmeAdminPermissions.BELIEF_QUERY) ? buildBeliefs(ctx) : List.of());
        data.put("voices", hasPerm(OmeAdminPermissions.VOICE_QUERY) ? buildVoices(ctx) : List.of());
        data.put("pipeline", hasPerm(OmeAdminPermissions.PIPELINE_QUERY) ? buildPipeline(ctx) : Map.of());
        data.put("staff", hasPerm(OmeAdminPermissions.STAFF_QUERY) ? rbacService.getStaffList() : List.of());
        data.put("settings", hasPerm(OmeAdminPermissions.SETTING_QUERY) ? getSettings() : Map.of());
        data.put("dashboard", hasPerm(OmeAdminPermissions.DASHBOARD_QUERY) ? getDashboard() : Map.of());
        boolean roleQuery = hasPerm(OmeAdminPermissions.ROLE_QUERY);
        boolean staffQuery = hasPerm(OmeAdminPermissions.STAFF_QUERY);
        data.put("roles", roleQuery ? rbacService.getRoleList()
                : staffQuery ? rbacService.getSimpleRoleList() : List.of());
        data.put("permissionTree", roleQuery ? rbacService.getPermissionTree() : List.of());
        return data;
    }

    private boolean hasPerm(String permission) {
        return securityFrameworkService.hasPermission(permission);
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
        long pendingCount = pending.size();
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
        OmeOpsSettingDO setting = opsSettingService.getSetting();
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("doorAlert", Boolean.TRUE.equals(setting.getDoorAlert()));
        map.put("powerAlert", Boolean.TRUE.equals(setting.getPowerAlert()));
        map.put("lensAlert", Boolean.TRUE.equals(setting.getLensAlert()));
        map.put("nightQuiet", Boolean.TRUE.equals(setting.getNightQuiet()));
        map.put("clipDelete", Boolean.TRUE.equals(setting.getClipDelete()));
        map.put("careSignalOnly", Boolean.TRUE.equals(setting.getCareSignalOnly()));
        // 置信度分层与云服务默认配额直接来源于后端生效配置，避免运营台文案与实际策略不一致
        map.put("confidenceHigh", omeProperties.getConfidence().getHigh());
        map.put("confidenceMid", omeProperties.getConfidence().getMid());
        Map<String, Object> quota = new LinkedHashMap<>();
        quota.put("recogLimit", omeProperties.getQuota().getRecogLimit());
        quota.put("asrLimit", omeProperties.getQuota().getAsrLimit());
        quota.put("recipeLimit", omeProperties.getQuota().getRecipeLimit());
        quota.put("costTarget", omeProperties.getQuota().getCostTarget());
        quota.put("costLimit", omeProperties.getQuota().getCostLimit());
        map.put("quota", quota);
        return map;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSetting(OmeAdminSettingSaveReqVO reqVO) {
        boolean enabled = reqVO.getEnabled() != null ? reqVO.getEnabled()
                : !opsSettingService.getSettingValue(reqVO.getKey());
        opsSettingService.updateSetting(reqVO.getKey(), enabled);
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
        if (user != null) {
            AdminUserDO update = new AdminUserDO();
            update.setId(user.getId());
            if (StrUtil.isNotBlank(reqVO.getPhone())) {
                update.setMobile(reqVO.getPhone());
            }
            update.setRemark(StrUtil.blankToDefault(reqVO.getRole(), "客服"));
            adminUserMapper.updateById(update);
            // 自助注册默认授予只读客服角色，更高权限由超级管理员在运营账号中分配
            RoleDO defaultRole = findRoleByCode(OmeAdminPermissions.ROLE_SUPPORT);
            if (defaultRole != null) {
                permissionService.assignUserRole(user.getId(), Collections.singleton(defaultRole.getId()));
            }
        }
        addLog("注册运营账号", reqVO.getUsername() + "（默认角色：客服）");
        return respVO;
    }

    private RoleDO findRoleByCode(String code) {
        return roleService.getRoleList().stream()
                .filter(role -> code.equals(role.getCode()))
                .filter(role -> CommonStatusEnum.ENABLE.getStatus().equals(role.getStatus()))
                .findFirst().orElse(null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void closeAlert(String id) {
        OmeAlertEventDO alert = findAlert(id);
        OmeAlertEventDO update = new OmeAlertEventDO();
        update.setId(alert.getId());
        update.setStatus("closed");
        update.setClosedAt(LocalDateTime.now());
        update.setClosedBy(SecurityFrameworkUtils.getLoginUserId());
        alertEventMapper.updateById(update);
        addLog("处理设备告警", StrUtil.blankToDefault(alert.getAlertNo(), id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void urgeClarification(String id) {
        OmeClarificationDO item = findClarification(id);
        OmeClarificationDO update = new OmeClarificationDO();
        update.setId(item.getId());
        update.setUrgeCount(item.getUrgeCount() == null ? 1 : item.getUrgeCount() + 1);
        update.setLastUrgedAt(LocalDateTime.now());
        update.setLastUrgedBy(SecurityFrameworkUtils.getLoginUserId());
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
        update.setUsedStatus("adopted");
        update.setAuditedBy(SecurityFrameworkUtils.getLoginUserId());
        update.setAuditedAt(LocalDateTime.now());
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
        if (!"pending_arrival".equals(order.getVerifyStatus())) {
            throw new IllegalArgumentException("当前订单无需核销");
        }
        OmeOrderDO update = new OmeOrderDO();
        update.setId(order.getId());
        update.setVerifyStatus("verified");
        update.setStatus("done");
        update.setVerifiedAt(LocalDateTime.now());
        update.setVerifiedBy(SecurityFrameworkUtils.getLoginUserId());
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
        update.setStatus("done");
        update.setResolvedAt(LocalDateTime.now());
        update.setResolution(StrUtil.blankToDefault(ticket.getResolution(), "售后处理完成"));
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
        update.setMediaStatus("uploaded");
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
        update.setStatus("queued");
        update.setStage("wait_retry");
        update.setAttempts(job.getAttempts() == null ? 1 : job.getAttempts() + 1);
        update.setErrorCode(null);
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
                .stage("wait_retry")
                .status("queued")
                .attempts(0)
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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDevice(Long deviceId, OmeAdminDeviceUpdateReqVO reqVO) {
        OmeDeviceDO device = deviceMapper.selectById(deviceId);
        if (device == null) {
            throw exception(DEVICE_NOT_EXISTS);
        }
        // 序列号全局唯一（仅约束未删除记录的 sn）
        if (StrUtil.isNotBlank(reqVO.getSn()) && !reqVO.getSn().equals(device.getSn())) {
            OmeDeviceDO existsSn = deviceMapper.selectBySn(reqVO.getSn());
            if (existsSn != null && !existsSn.getId().equals(deviceId)) {
                throw exception(DEVICE_SN_EXISTS);
            }
        }
        String oldSn = device.getSn();
        boolean snChanged = reqVO.getSn() != null && !reqVO.getSn().equals(oldSn);
        OmeDeviceDO update = new OmeDeviceDO();
        update.setId(device.getId());
        update.setName(reqVO.getName());
        if (reqVO.getSn() != null) {
            update.setSn(reqVO.getSn());
        }
        if (reqVO.getKind() != null) {
            update.setKind(reqVO.getKind());
        }
        if (reqVO.getRoom() != null) {
            update.setRoom(reqVO.getRoom());
        }
        if (reqVO.getFirmware() != null) {
            update.setFirmware(reqVO.getFirmware());
        }
        if (reqVO.getStatus() != null) {
            update.setStatus(reqVO.getStatus());
        }
        deviceMapper.updateById(update);
        if (snChanged) {
            deviceReleaseService.recordRelease(oldSn, "admin_change_sn");
        }
        boolean releasedStatus = "unbound".equals(reqVO.getStatus()) || "revoked".equals(reqVO.getStatus());
        if (releasedStatus) {
            deviceReleaseService.recordRelease(reqVO.getSn() != null ? reqVO.getSn() : oldSn, "admin_status");
        }
        if (StrUtil.isNotBlank(reqVO.getSn()) && !releasedStatus) {
            deviceReleaseService.clearRelease(reqVO.getSn());
        }
        // 运营将设备置为已解绑时同样清空家庭归属并记录解绑时间
        if ("unbound".equals(reqVO.getStatus()) && device.getHomeId() != null) {
            deviceMapper.update(null, new LambdaUpdateWrapper<OmeDeviceDO>()
                    .eq(OmeDeviceDO::getId, deviceId)
                    .set(OmeDeviceDO::getHomeId, null)
                    .set(OmeDeviceDO::getUserId, null)
                    .set(OmeDeviceDO::getHomeDisplay, false)
                    .set(OmeDeviceDO::getOnline, false)
                    .set(OmeDeviceDO::getUnbindAt, LocalDateTime.now()));
        }
        addLog("修改设备", StrUtil.blankToDefault(reqVO.getSn(), String.valueOf(device.getId())));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDevice(Long deviceId) {
        OmeDeviceDO device = deviceMapper.selectById(deviceId);
        if (device == null) {
            throw exception(DEVICE_NOT_EXISTS);
        }
        String detail = StrUtil.blankToDefault(device.getSn(), String.valueOf(device.getId()));
        OmeDeviceShadowDO shadow = shadowMapper.selectByDeviceId(deviceId);
        if (shadow != null) {
            shadowMapper.deleteById(shadow.getId());
        }
        OmeDeviceSettingDO setting = deviceSettingMapper.selectByDeviceId(deviceId);
        if (setting != null) {
            deviceSettingMapper.deleteById(setting.getId());
        }
        // 订阅按设备归属，删除设备时一并清理该设备的订阅与订阅项目
        List<OmeSubscriptionDO> deviceSubscriptions = subscriptionMapper.selectListByDeviceIds(Collections.singletonList(deviceId));
        if (CollUtil.isNotEmpty(deviceSubscriptions)) {
            subscriptionItemMapper.delete(new LambdaQueryWrapper<OmeSubscriptionItemDO>()
                    .in(OmeSubscriptionItemDO::getSubscriptionId, convertList(deviceSubscriptions, OmeSubscriptionDO::getId)));
            subscriptionMapper.delete(new LambdaQueryWrapper<OmeSubscriptionDO>()
                    .in(OmeSubscriptionDO::getId, convertList(deviceSubscriptions, OmeSubscriptionDO::getId)));
        }
        deviceMapper.deleteById(deviceId);
        deviceReleaseService.recordRelease(device.getSn(), "admin_delete_device");
        addLog("删除设备", detail);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(Long userId, OmeAdminUserUpdateReqVO reqVO) {
        MemberUserDO user = memberUserMapper.selectById(userId);
        if (user == null) {
            throw exception(USER_NOT_EXISTS);
        }
        if (reqVO.getStatus() == null || (reqVO.getStatus() != 0 && reqVO.getStatus() != 1)) {
            throw new IllegalArgumentException("用户状态不合法");
        }
        MemberUserUpdateReqVO updateReqVO = new MemberUserUpdateReqVO();
        updateReqVO.setId(userId);
        updateReqVO.setMobile(reqVO.getMobile());
        updateReqVO.setStatus(reqVO.getStatus().byteValue());
        updateReqVO.setNickname(StrUtil.nullToEmpty(reqVO.getNickname()));
        updateReqVO.setName(StrUtil.nullToEmpty(reqVO.getName()));
        updateReqVO.setEmail(StrUtil.nullToEmpty(reqVO.getEmail()));
        updateReqVO.setMark(StrUtil.nullToEmpty(reqVO.getMark()));
        updateReqVO.setSex(reqVO.getSex());
        updateReqVO.setBirthday(reqVO.getBirthday() == null ? null : reqVO.getBirthday().atStartOfDay());
        memberUserService.updateUser(updateReqVO);
        addLog("修改用户", displayName(user));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long userId) {
        MemberUserDO user = memberUserMapper.selectById(userId);
        if (user == null) {
            throw exception(USER_NOT_EXISTS);
        }
        // 1. 移除该用户在所有家庭中的成员关系，避免残留无效成员
        homeMemberMapper.deleteByUserId(userId);
        // 2. 处理其作为户主的家庭：有其他成员则转移户主，否则级联清理家庭、设备与业务数据
        List<OmeHomeDO> ownedHomes = homeMapper.selectList(new LambdaQueryWrapper<OmeHomeDO>()
                .eq(OmeHomeDO::getOwnerUserId, userId));
        for (OmeHomeDO home : ownedHomes) {
            List<OmeHomeMemberDO> remaining = homeMemberMapper.selectListByHomeId(home.getId());
            if (CollUtil.isNotEmpty(remaining)) {
                OmeHomeMemberDO nextOwner = remaining.get(0);
                homeMapper.updateById(OmeHomeDO.builder().id(home.getId())
                        .ownerUserId(nextOwner.getUserId()).build());
                homeMemberMapper.update(null, new LambdaUpdateWrapper<OmeHomeMemberDO>()
                        .eq(OmeHomeMemberDO::getId, nextOwner.getId())
                        .set(OmeHomeMemberDO::getRole, "owner"));
                // 家庭仍存在时，设备账号归属转移给新户主；订阅属于购买账号，不随户主转移
                deviceMapper.update(null, new LambdaUpdateWrapper<OmeDeviceDO>()
                        .eq(OmeDeviceDO::getHomeId, home.getId())
                        .set(OmeDeviceDO::getUserId, nextOwner.getUserId()));
            } else {
                deleteHomeCascade(home.getId());
            }
        }
        // 3. 清理与用户个人绑定的数据
        List<OmeSubscriptionDO> userSubscriptions = subscriptionMapper.selectListByUserId(userId);
        if (CollUtil.isNotEmpty(userSubscriptions)) {
            subscriptionItemMapper.delete(new LambdaQueryWrapper<OmeSubscriptionItemDO>()
                    .in(OmeSubscriptionItemDO::getSubscriptionId, convertList(userSubscriptions, OmeSubscriptionDO::getId)));
            subscriptionMapper.delete(new LambdaQueryWrapper<OmeSubscriptionDO>()
                    .eq(OmeSubscriptionDO::getUserId, userId));
        }
        messageMapper.delete(new LambdaQueryWrapper<OmeMessageDO>().eq(OmeMessageDO::getUserId, userId));
        ticketMapper.delete(new LambdaQueryWrapper<OmeTicketDO>().eq(OmeTicketDO::getUserId, userId));
        correctionMapper.delete(new LambdaQueryWrapper<OmeCorrectionDO>().eq(OmeCorrectionDO::getUserId, userId));
        voiceMapper.delete(new LambdaQueryWrapper<OmeVoiceInteractionDO>().eq(OmeVoiceInteractionDO::getUserId, userId));
        couponMapper.delete(new LambdaQueryWrapper<OmeCouponDO>().eq(OmeCouponDO::getUserId, userId));
        userSettingMapper.delete(new LambdaQueryWrapper<OmeUserSettingDO>().eq(OmeUserSettingDO::getUserId, userId));
        List<OmeOrderDO> userOrders = orderMapper.selectList(new LambdaQueryWrapper<OmeOrderDO>()
                .eq(OmeOrderDO::getUserId, userId));
        if (CollUtil.isNotEmpty(userOrders)) {
            List<Long> orderIds = convertList(userOrders, OmeOrderDO::getId);
            orderItemMapper.delete(new LambdaQueryWrapper<OmeOrderItemDO>().in(OmeOrderItemDO::getOrderId, orderIds));
            orderMapper.delete(new LambdaQueryWrapper<OmeOrderDO>().in(OmeOrderDO::getId, orderIds));
        }
        // 4. 清理会员的微信/社交绑定和登录令牌，避免残留绑定指向已删除的用户
        List<SocialUserBindDO> socialBinds = socialUserBindMapper.selectListByUserIdAndUserType(
                userId, UserTypeEnum.MEMBER.getValue());
        for (SocialUserBindDO bind : socialBinds) {
            socialUserBindMapper.deleteByUserTypeAndSocialUserId(
                    UserTypeEnum.MEMBER.getValue(), bind.getSocialUserId());
        }
        oauth2TokenCommonApi.removeAccessToken(userId, UserTypeEnum.MEMBER.getValue());
        // 5. 最后删除会员本身
        memberUserMapper.deleteById(userId);
        addLog("删除用户", displayName(user));
    }

    /**
     * 级联清理家庭：设备解绑保留硬件档案，家庭下会话/识别/库存/告警/订阅等家庭空间数据一并删除；
     * 订单、工单、纠错、语音、消息等账号级数据改按 user_id / device_id 归属清理
     */
    private void deleteHomeCascade(Long homeId) {
        OmeHomeDO home = homeMapper.selectById(homeId);
        Long ownerUserId = home == null ? null : home.getOwnerUserId();
        List<OmeDeviceDO> devices = deviceMapper.selectList(new LambdaQueryWrapper<OmeDeviceDO>()
                .eq(OmeDeviceDO::getHomeId, homeId));
        List<Long> deviceIds = convertList(devices, OmeDeviceDO::getId);
        List<OmeFridgeSessionDO> sessions = sessionMapper.selectList(new LambdaQueryWrapper<OmeFridgeSessionDO>()
                .eq(OmeFridgeSessionDO::getHomeId, homeId));
        List<Long> sessionIds = convertList(sessions, OmeFridgeSessionDO::getId);
        // 观测/待确认已改为通过会话、信念与设备派生家庭归属
        List<OmeObservationDO> observations = CollUtil.isEmpty(sessionIds) ? Collections.emptyList()
                : observationMapper.selectList(new LambdaQueryWrapper<OmeObservationDO>()
                        .in(OmeObservationDO::getSessionId, sessionIds));
        List<Long> observationIds = convertList(observations, OmeObservationDO::getId);
        List<OmeInventoryBeliefDO> beliefs = beliefMapper.selectList(new LambdaQueryWrapper<OmeInventoryBeliefDO>()
                .eq(OmeInventoryBeliefDO::getHomeId, homeId));
        List<Long> beliefIds = convertList(beliefs, OmeInventoryBeliefDO::getId);
        if (CollUtil.isNotEmpty(sessionIds)) {
            mediaAssetMapper.delete(new LambdaQueryWrapper<OmeMediaAssetDO>()
                    .in(OmeMediaAssetDO::getSessionId, sessionIds));
            pipelineJobMapper.delete(new LambdaQueryWrapper<OmePipelineJobDO>()
                    .in(OmePipelineJobDO::getSessionId, sessionIds));
            pipelineDlqMapper.delete(new LambdaQueryWrapper<OmePipelineDlqDO>()
                    .in(OmePipelineDlqDO::getSessionId, sessionIds));
        }
        sessionMapper.delete(new LambdaQueryWrapper<OmeFridgeSessionDO>().eq(OmeFridgeSessionDO::getHomeId, homeId));
        if (CollUtil.isNotEmpty(sessionIds)) {
            observationMapper.delete(new LambdaQueryWrapper<OmeObservationDO>().in(OmeObservationDO::getSessionId, sessionIds));
            clarificationMapper.delete(new LambdaQueryWrapper<OmeClarificationDO>().in(OmeClarificationDO::getSessionId, sessionIds));
        }
        beliefMapper.delete(new LambdaQueryWrapper<OmeInventoryBeliefDO>().eq(OmeInventoryBeliefDO::getHomeId, homeId));
        if (CollUtil.isNotEmpty(deviceIds)) {
            clarificationMapper.delete(new LambdaQueryWrapper<OmeClarificationDO>().in(OmeClarificationDO::getDeviceId, deviceIds));
        }
        if (CollUtil.isNotEmpty(beliefIds)) {
            clarificationMapper.delete(new LambdaQueryWrapper<OmeClarificationDO>().in(OmeClarificationDO::getBeliefId, beliefIds));
        }
        alertEventMapper.delete(new LambdaQueryWrapper<OmeAlertEventDO>().eq(OmeAlertEventDO::getHomeId, homeId));
        reportMapper.delete(new LambdaQueryWrapper<OmeReportDO>().eq(OmeReportDO::getHomeId, homeId));
        // 语音/工单/消息已改为按账号或设备归属，按设备与户主清理
        if (CollUtil.isNotEmpty(deviceIds)) {
            voiceMapper.delete(new LambdaQueryWrapper<OmeVoiceInteractionDO>()
                    .in(OmeVoiceInteractionDO::getDeviceId, deviceIds));
            ticketMapper.delete(new LambdaQueryWrapper<OmeTicketDO>()
                    .in(OmeTicketDO::getDeviceId, deviceIds));
            messageMapper.delete(new LambdaQueryWrapper<OmeMessageDO>()
                    .in(OmeMessageDO::getDeviceId, deviceIds));
        }
        if (ownerUserId != null) {
            voiceMapper.delete(new LambdaQueryWrapper<OmeVoiceInteractionDO>().eq(OmeVoiceInteractionDO::getUserId, ownerUserId));
            ticketMapper.delete(new LambdaQueryWrapper<OmeTicketDO>().eq(OmeTicketDO::getUserId, ownerUserId));
            correctionMapper.delete(new LambdaQueryWrapper<OmeCorrectionDO>().eq(OmeCorrectionDO::getUserId, ownerUserId));
        }
        // 纠错记录可能由其他家庭成员提交，按关联观测/信念一并清理
        if (CollUtil.isNotEmpty(observationIds)) {
            correctionMapper.delete(new LambdaQueryWrapper<OmeCorrectionDO>()
                    .in(OmeCorrectionDO::getObservationId, observationIds));
        }
        if (CollUtil.isNotEmpty(beliefIds)) {
            correctionMapper.delete(new LambdaQueryWrapper<OmeCorrectionDO>()
                    .in(OmeCorrectionDO::getBeliefId, beliefIds));
        }
        List<OmeShoppingListDO> lists = shoppingListMapper.selectList(new LambdaQueryWrapper<OmeShoppingListDO>()
                .eq(OmeShoppingListDO::getHomeId, homeId));
        if (CollUtil.isNotEmpty(lists)) {
            List<Long> listIds = convertList(lists, OmeShoppingListDO::getId);
            shoppingItemMapper.delete(new LambdaQueryWrapper<OmeShoppingItemDO>()
                    .in(OmeShoppingItemDO::getListId, listIds));
            shoppingListMapper.delete(new LambdaQueryWrapper<OmeShoppingListDO>().eq(OmeShoppingListDO::getHomeId, homeId));
        }
        // 订单与订阅改为账号级数据：删除用户时已按 user_id 清理，这里不再按家庭删除
        entitlementMapper.delete(new LambdaQueryWrapper<OmeEntitlementDO>().eq(OmeEntitlementDO::getHomeId, homeId));
        quotaMapper.delete(new LambdaQueryWrapper<OmeCloudQuotaDO>().eq(OmeCloudQuotaDO::getHomeId, homeId));
        // 设备不物理删除，解绑后保留硬件档案供重新分配（包含 revoked 等非 bound 状态设备）
        for (OmeDeviceDO device : devices) {
            deviceReleaseService.recordRelease(device.getSn(), "admin_delete_user");
            deviceMapper.update(null, new LambdaUpdateWrapper<OmeDeviceDO>()
                    .eq(OmeDeviceDO::getId, device.getId())
                    .set(OmeDeviceDO::getHomeId, null)
                    .set(OmeDeviceDO::getUserId, null)
                    .set(OmeDeviceDO::getStatus, "unbound")
                    .set(OmeDeviceDO::getHomeDisplay, false)
                    .set(OmeDeviceDO::getOnline, false)
                    .set(OmeDeviceDO::getUnbindAt, LocalDateTime.now()));
            OmeDeviceShadowDO shadow = shadowMapper.selectByDeviceId(device.getId());
            if (shadow != null) {
                shadowMapper.update(null, new LambdaUpdateWrapper<OmeDeviceShadowDO>()
                        .eq(OmeDeviceShadowDO::getId, shadow.getId())
                        .set(OmeDeviceShadowDO::getOnline, false)
                        .set(OmeDeviceShadowDO::getVersion, shadow.getVersion() == null ? 1 : shadow.getVersion() + 1));
            }
        }
        homeMemberMapper.deleteByHomeId(homeId);
        homeMapper.deleteById(homeId);
    }

    private Context loadContext() {
        Context ctx = new Context();
        ctx.homes = homeMapper.selectList();
        ctx.homeMap = ctx.homes.stream().collect(Collectors.toMap(OmeHomeDO::getId, Function.identity(), (a, b) -> a));
        // 只统计有效家庭成员，已停用/待接受邀请的成员不参与展示
        ctx.members = homeMemberMapper.selectList().stream()
                .filter(item -> item.getStatus() == null || "active".equals(item.getStatus()))
                .toList();
        ctx.devices = deviceMapper.selectList();
        ctx.deviceMap = ctx.devices.stream().collect(Collectors.toMap(OmeDeviceDO::getId, Function.identity(), (a, b) -> a));
        ctx.shadows = shadowMapper.selectList();
        ctx.shadowMap = ctx.shadows.stream()
                .filter(item -> item.getDeviceId() != null)
                .collect(Collectors.toMap(OmeDeviceShadowDO::getDeviceId, Function.identity(), (a, b) -> a));
        ctx.deviceSettings = deviceSettingMapper.selectList();
        ctx.deviceSettingMap = ctx.deviceSettings.stream()
                .filter(item -> item.getDeviceId() != null)
                .collect(Collectors.toMap(OmeDeviceSettingDO::getDeviceId, Function.identity(), (a, b) -> a));
        ctx.sessions = sessionMapper.selectList();
        ctx.sessionMap = ctx.sessions.stream().collect(Collectors.toMap(OmeFridgeSessionDO::getId, Function.identity(), (a, b) -> a));
        ctx.observations = observationMapper.selectList();
        ctx.observationCountBySession = ctx.observations.stream()
                .filter(item -> item.getSessionId() != null)
                .collect(Collectors.groupingBy(OmeObservationDO::getSessionId, Collectors.counting()));
        ctx.beliefs = beliefMapper.selectList();
        ctx.beliefMap = ctx.beliefs.stream().collect(Collectors.toMap(OmeInventoryBeliefDO::getId, Function.identity(), (a, b) -> a));
        ctx.fridgeModels = fridgeModelMapper.selectList();
        ctx.fridgeModelMap = ctx.fridgeModels.stream()
                .collect(Collectors.toMap(OmeFridgeModelDO::getId, Function.identity(), (a, b) -> a));
        List<OmeOrderItemDO> orderItems = orderItemMapper.selectList();
        ctx.orderItemMap = orderItems.stream()
                .filter(item -> item.getOrderId() != null)
                .collect(Collectors.groupingBy(OmeOrderItemDO::getOrderId));
        ctx.users = memberUserMapper.selectList();
        ctx.userMap = ctx.users.stream().collect(Collectors.toMap(MemberUserDO::getId, Function.identity(), (a, b) -> a));
        ctx.subscriptions = subscriptionMapper.selectList();
        ctx.subscriptionItemMap = subscriptionItemMapper.selectListBySubscriptionIds(
                        convertList(ctx.subscriptions, OmeSubscriptionDO::getId))
                .stream().collect(Collectors.groupingBy(OmeSubscriptionItemDO::getSubscriptionId));
        ctx.alerts = alertEventMapper.selectList();
        ctx.homesByUser = new java.util.HashMap<>();
        for (OmeHomeDO home : ctx.homes) {
            if (home.getOwnerUserId() != null) {
                ctx.homesByUser.computeIfAbsent(home.getOwnerUserId(), key -> new ArrayList<>()).add(home);
            }
        }
        for (OmeHomeMemberDO member : ctx.members) {
            if (member.getUserId() == null || member.getHomeId() == null) {
                continue;
            }
            OmeHomeDO home = ctx.homeMap.get(member.getHomeId());
            if (home == null) {
                continue;
            }
            List<OmeHomeDO> homes = ctx.homesByUser.computeIfAbsent(member.getUserId(), key -> new ArrayList<>());
            if (homes.stream().noneMatch(item -> item.getId().equals(home.getId()))) {
                homes.add(home);
            }
        }
        return ctx;
    }

    private List<Map<String, Object>> buildDevices(Context ctx) {
        Map<Long, Long> alertCount = ctx.alerts.stream()
                .filter(item -> item.getDeviceId() != null && !"已关闭".equals(item.getStatus()) && !"closed".equals(item.getStatus()))
                .collect(Collectors.groupingBy(OmeAlertEventDO::getDeviceId, Collectors.counting()));
        List<Map<String, Object>> list = new ArrayList<>();
        for (OmeDeviceDO device : ctx.devices) {
            OmeHomeDO home = device.getHomeId() == null ? null : ctx.homeMap.get(device.getHomeId());
            Long accountUserId = accountUserId(ctx, device);
            MemberUserDO owner = accountUserId == null ? null : ctx.userMap.get(accountUserId);
            OmeDeviceShadowDO shadow = ctx.shadowMap.get(device.getId());
            OmeFridgeModelDO model = device.getModelId() == null ? null : ctx.fridgeModelMap.get(device.getModelId());
            OmeFridgeSessionDO latestSession = latestSessionOf(ctx, device.getId());
            boolean online = shadow != null && shadow.getOnline() != null ? shadow.getOnline()
                    : Boolean.TRUE.equals(device.getOnline());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", StrUtil.blankToDefault(device.getSn(), String.valueOf(device.getId())));
            row.put("deviceId", device.getId());
            row.put("name", StrUtil.blankToDefault(device.getName(), ""));
            row.put("sn", StrUtil.blankToDefault(device.getSn(), ""));
            row.put("kind", StrUtil.blankToDefault(device.getKind(), "ome"));
            row.put("room", StrUtil.blankToDefault(device.getRoom(), ""));
            row.put("wifiSsid", StrUtil.blankToDefault(device.getWifiSsid(), ""));
            row.put("provisionStatus", StrUtil.blankToDefault(device.getProvisionStatus(), "unprovisioned"));
            row.put("user", StrUtil.blankToDefault(displayName(owner), "未绑定"));
            row.put("userId", accountUserId);
            row.put("city", home == null ? "" : StrUtil.blankToDefault(home.getCity(), ""));
            row.put("online", online);
            // 供电/网络/镜头/门状态均来自设备影子，型号名来自型号表，最近事件来自会话表
            row.put("power", displayPowerSource(shadow == null ? null : shadow.getPowerSource()));
            row.put("wifi", displayWifi(shadow == null ? null : shadow.getWifiRssi(), online));
            row.put("lens", displayLens(shadow == null ? null : shadow.getLensStatus()));
            row.put("firmware", StrUtil.blankToDefault(device.getFirmware(), "—"));
            row.put("door", displayDoor(shadow == null ? null : shadow.getDoorState()));
            row.put("lastEvent", latestSession == null ? "—" : formatTime(latestSession.getOpenedAt()));
            row.put("fridge", model == null ? StrUtil.blankToDefault(device.getName(), "")
                    : StrUtil.blankToDefault(model.getBrand() + " " + model.getDoorType(), device.getName()));
            row.put("alerts", alertCount.getOrDefault(device.getId(), 0L));
            row.put("status", StrUtil.blankToDefault(device.getStatus(), "bound"));
            row.put("settings", buildDeviceSettings(ctx.deviceSettingMap.get(device.getId())));
            list.add(row);
        }
        return list;
    }

    private Map<String, Object> buildDeviceSettings(OmeDeviceSettingDO setting) {
        Map<String, Object> map = new LinkedHashMap<>();
        String broadcast = setting == null || StrUtil.isBlank(setting.getBroadcast()) ? "expiry" : setting.getBroadcast();
        map.put("broadcast", displayBroadcast(broadcast));
        map.put("nightMute", setting == null || setting.getNightMute() == null || Boolean.TRUE.equals(setting.getNightMute()));
        map.put("alertDoor", setting == null || setting.getAlertDoor() == null || Boolean.TRUE.equals(setting.getAlertDoor()));
        map.put("alertPower", setting == null || setting.getAlertPower() == null || Boolean.TRUE.equals(setting.getAlertPower()));
        map.put("alertAbnormal", setting == null || setting.getAlertAbnormal() == null || Boolean.TRUE.equals(setting.getAlertAbnormal()));
        map.put("imageConsent", setting == null || setting.getImageConsent() == null || Boolean.TRUE.equals(setting.getImageConsent()));
        map.put("voiceConsent", setting != null && Boolean.TRUE.equals(setting.getVoiceConsent()));
        map.put("roommateAck", setting != null && Boolean.TRUE.equals(setting.getRoommateAck()));
        return map;
    }

    private String displayBroadcast(String broadcast) {
        if (broadcast == null) {
            return "只提醒临期";
        }
        return switch (broadcast) {
            case "normal" -> "正常播报";
            case "quiet" -> "安静";
            case "off" -> "不主动播报";
            default -> "只提醒临期";
        };
    }

    private List<Map<String, Object>> buildAlerts(Context ctx) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (OmeAlertEventDO alert : ctx.alerts) {
            OmeDeviceDO device = alert.getDeviceId() == null ? null : ctx.deviceMap.get(alert.getDeviceId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", StrUtil.blankToDefault(alert.getAlertNo(), "AL-" + alert.getId()));
            row.put("device", device == null ? "" : StrUtil.blankToDefault(device.getSn(), String.valueOf(device.getId())));
            row.put("user", ownerName(ctx, alert.getHomeId()));
            row.put("userId", ownerUserId(ctx, alert.getHomeId()));
            row.put("type", displayAlertType(alert.getType()));
            row.put("level", displayAlertLevel(alert.getSeverity()));
            row.put("detail", displayAlertDetail(alert));
            row.put("time", formatTime(alert.getCreateTime()));
            row.put("status", displayAlertStatus(alert.getStatus()));
            list.add(row);
        }
        list.sort(Comparator.comparing(item -> String.valueOf(item.get("id"))));
        return list;
    }

    private List<Map<String, Object>> buildUsers(Context ctx) {
        Map<Long, Long> deviceCount = ctx.devices.stream()
                .filter(item -> item.getHomeId() != null && "bound".equals(item.getStatus()))
                .collect(Collectors.groupingBy(OmeDeviceDO::getHomeId, Collectors.counting()));
        // 订阅按设备归属：同一设备被多个账号添加时，各账号都可使用该设备的订阅功能
        Map<Long, OmeSubscriptionDO> subByDevice = ctx.subscriptions.stream()
                .filter(item -> item.getDeviceId() != null)
                .sorted(Comparator.comparing(OmeSubscriptionDO::getId).reversed())
                .collect(Collectors.toMap(OmeSubscriptionDO::getDeviceId, Function.identity(), (a, b) -> a));
        Map<Long, OmeSubscriptionDO> subByUser = ctx.subscriptions.stream()
                .filter(item -> item.getUserId() != null)
                .sorted(Comparator.comparing(OmeSubscriptionDO::getId).reversed())
                .collect(Collectors.toMap(OmeSubscriptionDO::getUserId, Function.identity(), (a, b) -> a));
        Map<Long, List<OmeDeviceDO>> devicesByHome = ctx.devices.stream()
                .filter(item -> item.getHomeId() != null && "bound".equals(item.getStatus()))
                .collect(Collectors.groupingBy(OmeDeviceDO::getHomeId));
        Map<Long, List<OmeHomeDO>> homesByUser = new java.util.HashMap<>();
        for (OmeHomeDO home : ctx.homes) {
            if (home.getOwnerUserId() != null) {
                homesByUser.computeIfAbsent(home.getOwnerUserId(), key -> new ArrayList<>()).add(home);
            }
        }
        for (OmeHomeMemberDO member : ctx.members) {
            if (member.getUserId() == null || member.getHomeId() == null) {
                continue;
            }
            OmeHomeDO home = ctx.homeMap.get(member.getHomeId());
            if (home == null) {
                continue;
            }
            List<OmeHomeDO> homes = homesByUser.computeIfAbsent(member.getUserId(), key -> new ArrayList<>());
            if (homes.stream().noneMatch(item -> item.getId().equals(home.getId()))) {
                homes.add(home);
            }
        }
        List<Map<String, Object>> list = new ArrayList<>();
        for (MemberUserDO user : ctx.users) {
            List<OmeHomeDO> homes = homesByUser.getOrDefault(user.getId(), Collections.emptyList());
            // 订阅随设备走：账号作为户主或成员所在家庭内的已绑定设备均可使用订阅功能
            OmeSubscriptionDO sub = null;
            for (OmeHomeDO home : homes) {
                for (OmeDeviceDO device : devicesByHome.getOrDefault(home.getId(), Collections.emptyList())) {
                    OmeSubscriptionDO deviceSub = subByDevice.get(device.getId());
                    if (deviceSub != null && (sub == null || deviceSub.getId() > sub.getId())) {
                        sub = deviceSub;
                    }
                }
            }
            if (sub == null) {
                sub = subByUser.get(user.getId());
            }
            long devices = homes.stream().mapToLong(home -> deviceCount.getOrDefault(home.getId(), 0L)).sum();
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", "U" + user.getId());
            row.put("userId", user.getId());
            row.put("name", displayName(user));
            row.put("nickname", StrUtil.blankToDefault(user.getNickname(), ""));
            row.put("realName", StrUtil.blankToDefault(user.getName(), ""));
            row.put("phone", user.getMobile());
            row.put("mobile", StrUtil.blankToDefault(user.getMobile(), ""));
            row.put("email", StrUtil.blankToDefault(user.getEmail(), ""));
            row.put("sex", user.getSex() == null ? 0 : user.getSex());
            row.put("birthday", user.getBirthday() == null ? "" : user.getBirthday().toLocalDate().toString());
            row.put("mark", StrUtil.blankToDefault(user.getMark(), ""));
            row.put("devices", devices);
            row.put("plan", displayUserPlan(sub));
            row.put("statusCode", user.getStatus() == null ? 0 : user.getStatus());
            row.put("status", user.getStatus() != null && user.getStatus() == 0 ? "正常" : "停用");
            row.put("last", formatTime(user.getLoginDate()));
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> buildFamilies(Context ctx) {
        Map<Long, Long> memberCount = ctx.members.stream()
                .filter(item -> item.getHomeId() != null)
                .collect(Collectors.groupingBy(OmeHomeMemberDO::getHomeId, Collectors.counting()));
        // 同一家庭可能绑定多台设备（冰箱、摄像头等），不能只取第一台
        Map<Long, List<OmeDeviceDO>> homeDevices = ctx.devices.stream()
                .filter(item -> item.getHomeId() != null && "bound".equals(item.getStatus()))
                .collect(Collectors.groupingBy(OmeDeviceDO::getHomeId));
        List<Map<String, Object>> list = new ArrayList<>();
        for (OmeHomeDO home : ctx.homes) {
            MemberUserDO owner = ctx.userMap.get(home.getOwnerUserId());
            List<OmeDeviceDO> devices = homeDevices.getOrDefault(home.getId(), Collections.emptyList());
            String deviceSnJoined = devices.stream()
                    .map(device -> StrUtil.blankToDefault(device.getSn(), String.valueOf(device.getId())))
                    .collect(Collectors.joining("、"));
            List<Map<String, Object>> deviceRows = new ArrayList<>();
            for (OmeDeviceDO device : devices) {
                Map<String, Object> deviceRow = new LinkedHashMap<>();
                deviceRow.put("id", StrUtil.blankToDefault(device.getSn(), String.valueOf(device.getId())));
                deviceRow.put("name", StrUtil.blankToDefault(device.getName(), ""));
                deviceRow.put("kind", StrUtil.blankToDefault(device.getKind(), "ome"));
                deviceRows.add(deviceRow);
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", "H-" + home.getId());
            row.put("homeId", home.getId());
            row.put("name", home.getName());
            row.put("owner", displayName(owner));
            row.put("members", memberCount.getOrDefault(home.getId(), 0L));
            row.put("city", StrUtil.blankToDefault(home.getCity(), ""));
            row.put("device", StrUtil.blankToDefault(deviceSnJoined, "—"));
            row.put("deviceCount", devices.size());
            row.put("devices", deviceRows);
            row.put("care", Boolean.TRUE.equals(home.getCareEnabled()) ? "已开启" : "未开启");
            row.put("updated", formatTime(home.getUpdateTime()));
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> buildEvents(Context ctx) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (OmeObservationDO item : ctx.observations) {
            Long homeId = observationHomeId(ctx, item);
            OmeDeviceDO device = ctx.deviceMap.get(item.getDeviceId());
            int conf = item.getConfidence() == null ? 0 : item.getConfidence();
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", "EV-" + item.getId());
            row.put("device", device == null ? "" : device.getSn());
            row.put("user", ownerName(ctx, homeId));
            row.put("userId", ownerUserId(ctx, homeId));
            row.put("item", StrUtil.blankToDefault(item.getName(), ""));
            row.put("conf", conf);
            row.put("tier", confidenceTier(conf));
            row.put("time", formatTime(item.getCreateTime()));
            // 片段处理结果的展示文案由系统隐私策略派生，不再在观测表冗余存储
            row.put("clip", opsSettingService.isClipDeleteEnabled() ? "识别后已删除" : "已保留");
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
            Long homeId = clarificationHomeId(ctx, item);
            OmeDeviceDO device = item.getDeviceId() == null ? null : ctx.deviceMap.get(item.getDeviceId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", "PD-" + item.getId());
            row.put("user", ownerName(ctx, homeId));
            row.put("userId", ownerUserId(ctx, homeId));
            row.put("device", device == null ? "" : device.getSn());
            row.put("putAt", formatTime(item.getCreateTime()));
            // 当前判断、候选与置信度从关联库存信念与选项 JSON 派生
            OmeInventoryBeliefDO belief = item.getBeliefId() == null ? null : ctx.beliefMap.get(item.getBeliefId());
            row.put("guess", belief != null && StrUtil.isNotBlank(belief.getName()) ? belief.getName() : item.getQuestion());
            row.put("candidates", joinOptions(item.getOptionsJson()));
            row.put("conf", belief == null || belief.getConfidence() == null ? 0 : belief.getConfidence());
            row.put("wait", waitText(item.getCreateTime()));
            row.put("status", item.getUrgeCount() != null && item.getUrgeCount() > 0 ? "已催办" : "待用户确认");
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> buildCorrections(Context ctx) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (OmeCorrectionDO item : correctionMapper.selectList()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", item.getCorrectionNo());
            row.put("user", item.getUserId() == null ? "未绑定" : StrUtil.blankToDefault(displayName(ctx.userMap.get(item.getUserId())), "未绑定"));
            row.put("userId", item.getUserId());
            row.put("from", item.getFromName());
            row.put("to", item.getToName());
            row.put("source", displayCorrectionSource(item.getSource()));
            row.put("time", formatTime(item.getCreateTime()));
            row.put("used", displayCorrectionStatus(item.getUsedStatus()));
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> buildQuotas(Context ctx) {
        List<Map<String, Object>> list = new ArrayList<>();
        // 云配额按当前自然月展示，避免把历史账期误认为本月用量
        List<Long> homeIds = convertList(ctx.homes, OmeHomeDO::getId);
        if (CollUtil.isEmpty(homeIds)) {
            return list;
        }
        for (OmeCloudQuotaDO item : quotaMapper.selectListByHomeIdsAndPeriod(homeIds, OmeCloudQuotaMapper.currentPeriod())) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("user", ownerName(ctx, item.getHomeId()));
            row.put("userId", ownerUserId(ctx, item.getHomeId()));
            row.put("homeId", item.getHomeId());
            row.put("recog", nvl(item.getRecogUsed()));
            row.put("recogLimit", nvl(item.getRecogLimit(), omeProperties.getQuota().getRecogLimit()));
            row.put("asr", nvl(item.getAsrUsed()));
            row.put("asrLimit", nvl(item.getAsrLimit(), omeProperties.getQuota().getAsrLimit()));
            row.put("recipe", nvl(item.getRecipeUsed()));
            row.put("recipeLimit", nvl(item.getRecipeLimit(), omeProperties.getQuota().getRecipeLimit()));
            row.put("cost", item.getCost() == null ? 0D : item.getCost().doubleValue());
            row.put("degrade", Boolean.TRUE.equals(item.getDegrade()));
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> buildSubscriptions(Context ctx) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (OmeSubscriptionDO item : ctx.subscriptions) {
            // 订阅按设备归属，user_id 为订阅开启者（首次开通/购买该订阅的账号）
            OmeDeviceDO device = item.getDeviceId() == null ? null : ctx.deviceMap.get(item.getDeviceId());
            MemberUserDO starter = item.getUserId() == null ? null : ctx.userMap.get(item.getUserId());
            List<OmeSubscriptionItemDO> subscriptionItems = ctx.subscriptionItemMap == null
                    ? Collections.emptyList()
                    : ctx.subscriptionItemMap.getOrDefault(item.getId(), Collections.emptyList());
            if (CollUtil.isEmpty(subscriptionItems)) {
                // 存量订阅未落明细时按方案目录兜底
                subscriptionItems = SubscriptionPlanCatalog.defaultItems(item.getPlanCode(), item.getId());
            }
            List<Map<String, Object>> itemRows = new ArrayList<>();
            for (OmeSubscriptionItemDO subscriptionItem : subscriptionItems) {
                Map<String, Object> itemRow = new LinkedHashMap<>();
                itemRow.put("code", subscriptionItem.getFeatureCode());
                itemRow.put("name", StrUtil.blankToDefault(subscriptionItem.getFeatureName(),
                        SubscriptionPlanCatalog.featureName(subscriptionItem.getFeatureCode())));
                itemRow.put("enabled", !Boolean.FALSE.equals(subscriptionItem.getEnabled()));
                itemRows.add(itemRow);
            }
            List<String> enabledNames = itemRows.stream()
                    .filter(row -> Boolean.TRUE.equals(row.get("enabled")))
                    .map(row -> String.valueOf(row.get("name")))
                    .toList();
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", "SUB-" + item.getId());
            row.put("deviceId", item.getDeviceId());
            row.put("device", device == null ? "—" : StrUtil.blankToDefault(device.getSn(), String.valueOf(device.getId())));
            row.put("deviceName", device == null ? "" : StrUtil.blankToDefault(device.getName(), ""));
            row.put("starter", starter == null ? "未绑定" : StrUtil.blankToDefault(displayName(starter), "未绑定"));
            row.put("starterId", item.getUserId());
            row.put("plan", item.getPlanName());
            row.put("items", itemRows);
            row.put("itemSummary", String.join("、", enabledNames));
            row.put("itemCount", enabledNames.size());
            row.put("price", displayPrice(item.getPrice(), item.getBillingCycle()));
            row.put("startTime", formatTime(item.getStartTime()));
            row.put("expire", item.getEndTime() == null ? "" : item.getEndTime().toLocalDate().format(DATE_FMT));
            row.put("autoRenew", Boolean.TRUE.equals(item.getAutoRenew()) ? "自动续费" : "手动续费");
            row.put("status", displaySubStatus(item));
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> buildOrders(Context ctx) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (OmeOrderDO item : orderMapper.selectList()) {
            // 订单归属账号（user_id）
            MemberUserDO user = item.getUserId() == null ? null : ctx.userMap.get(item.getUserId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", item.getOrderNo());
            row.put("user", StrUtil.blankToDefault(displayName(user), "未绑定"));
            row.put("userId", item.getUserId());
            row.put("channel", StrUtil.blankToDefault(item.getChannel(), item.getPlatform()));
            row.put("platform", item.getPlatform());
            row.put("status", item.getStatus());
            // 订单商品以结构化明细返回，列表只展示摘要，完整明细在详情抽屉中展开
            List<OmeOrderItemDO> orderItems = ctx.orderItemMap.getOrDefault(item.getId(), Collections.emptyList());
            List<Map<String, Object>> itemRows = new ArrayList<>();
            int itemCount = 0;
            for (OmeOrderItemDO orderItem : orderItems) {
                int qty = orderItem.getQty() == null ? 1 : orderItem.getQty();
                double price = orderItem.getPrice() == null ? 0D : orderItem.getPrice().doubleValue();
                Map<String, Object> itemRow = new LinkedHashMap<>();
                itemRow.put("name", StrUtil.blankToDefault(orderItem.getName(), "未命名商品"));
                itemRow.put("spec", StrUtil.blankToDefault(orderItem.getSpec(), ""));
                itemRow.put("qty", qty);
                itemRow.put("price", price);
                itemRow.put("subtotal", BigDecimal.valueOf(price).multiply(BigDecimal.valueOf(qty))
                        .setScale(2, RoundingMode.HALF_UP).doubleValue());
                itemRows.add(itemRow);
                itemCount += qty;
            }
            row.put("items", itemRows);
            row.put("itemSummary", itemRows.stream().map(m -> String.valueOf(m.get("name")))
                    .collect(Collectors.joining("、")));
            row.put("skuCount", itemRows.size());
            row.put("itemCount", itemCount);
            row.put("amount", item.getAmount() == null ? 0D : item.getAmount().doubleValue());
            row.put("freight", item.getFreight() == null ? 0D : item.getFreight().doubleValue());
            row.put("commission", item.getCommission() == null ? 0D : item.getCommission().doubleValue());
            row.put("jump", displayOrderJump(item.getJumpStatus()));
            row.put("verify", displayOrderVerify(item.getVerifyStatus()));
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
            row.put("coverage", item.getCoveragePct() == null ? "0%" : item.getCoveragePct() + "%");
            row.put("status", displayFirmwareStatus(item.getStatus()));
            row.put("time", item.getPublishedAt() == null ? "" : item.getPublishedAt().format(DATE_FMT));
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> buildTickets(Context ctx) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (OmeTicketDO item : ticketMapper.selectList()) {
            OmeDeviceDO device = item.getDeviceId() == null ? null : ctx.deviceMap.get(item.getDeviceId());
            MemberUserDO reporter = item.getUserId() == null ? null : ctx.userMap.get(item.getUserId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", item.getTicketNo());
            row.put("user", reporter != null ? displayName(reporter) : "未绑定");
            row.put("userId", item.getUserId());
            row.put("device", device == null ? "" : StrUtil.blankToDefault(device.getSn(), ""));
            row.put("type", item.getType());
            row.put("detail", item.getDetail());
            row.put("status", displayTicketStatus(item.getStatus()));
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
            // 审计对象由 targetType + targetId 组合派生，兼容旧版单列 target 展示
            row.put("target", displayPrivacyTarget(item));
            row.put("actorId", item.getActorId());
            row.put("ip", StrUtil.blankToDefault(item.getIp(), ""));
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
            row.put("ip", StrUtil.blankToDefault(item.getIp(), ""));
            row.put("result", StrUtil.blankToDefault(item.getResult(), "success"));
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> buildSessions(Context ctx) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (OmeFridgeSessionDO item : ctx.sessions) {
            OmeDeviceDO device = ctx.deviceMap.get(item.getDeviceId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", item.getSessionNo());
            row.put("device", device == null ? "" : device.getSn());
            row.put("user", ownerName(ctx, item.getHomeId()));
            row.put("userId", ownerUserId(ctx, item.getHomeId()));
            row.put("zone", displayZone(item.getZone()));
            row.put("openedAt", formatTime(item.getOpenedAt()));
            row.put("closedAt", item.getClosedAt() == null ? "—" : formatTime(item.getClosedAt()));
            row.put("duration", durationText(item.getOpenedAt(), item.getClosedAt()));
            row.put("status", displaySessionStatus(item.getStatus()));
            row.put("media", displayMediaStatus(item.getMediaStatus()));
            row.put("observations", ctx.observationCountBySession.getOrDefault(item.getId(), 0L));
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
            OmeFridgeSessionDO lastSession = shadow == null || shadow.getLastSessionId() == null
                    ? null : ctx.sessionMap.get(shadow.getLastSessionId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("device", StrUtil.blankToDefault(device.getSn(), String.valueOf(device.getId())));
            row.put("user", ownerName(ctx, device.getHomeId()));
            row.put("userId", accountUserId(ctx, device));
            boolean online = shadow != null && shadow.getOnline() != null ? shadow.getOnline()
                    : Boolean.TRUE.equals(device.getOnline());
            row.put("online", online);
            // 门/安装/供电/设备状态都由设备影子派生；状态列为英文枚举，展示时翻译中文
            row.put("door", displayDoor(shadow == null ? null : shadow.getDoorState()));
            row.put("tof", shadow == null || shadow.getTofCm() == null ? "—" : shadow.getTofCm() + " cm");
            row.put("install", shadow == null ? "待检测" : displayInstall(shadow.getInstallStatus()));
            row.put("power", displayPowerSource(shadow == null ? null : shadow.getPowerSource()));
            row.put("battery", shadow == null || shadow.getBattery() == null ? "—" : shadow.getBattery() + "%");
            row.put("heartbeat", shadow == null ? "—" : formatTime(shadow.getLastHeartbeatAt()));
            row.put("storage", shadow == null || shadow.getStoragePct() == null ? "—" : shadow.getStoragePct() + "%");
            row.put("wifi", displayWifi(shadow == null ? null : shadow.getWifiRssi(), online));
            row.put("lens", displayLens(shadow == null ? null : shadow.getLensStatus()));
            row.put("camera", shadow == null ? "未知" : displayQuality(shadow.getCameraStatus()));
            row.put("mic", shadow == null ? "未知" : displayQuality(shadow.getMicStatus()));
            row.put("speaker", shadow == null ? "未知" : displayQuality(shadow.getSpeakerStatus()));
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
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", "IC-" + item.getId());
            row.put("device", device == null ? "" : device.getSn());
            row.put("user", device == null ? "未绑定" : ownerName(ctx, device.getHomeId()));
            row.put("userId", device == null ? null : accountUserId(ctx, device));
            row.put("camera", Boolean.TRUE.equals(item.getCameraOk()));
            row.put("tof", Boolean.TRUE.equals(item.getTofOk()));
            row.put("mic", Boolean.TRUE.equals(item.getMicOk()));
            row.put("speaker", Boolean.TRUE.equals(item.getSpeakerOk()));
            row.put("network", Boolean.TRUE.equals(item.getNetworkOk()));
            row.put("result", displayInstallResult(item.getResult(), item.getCameraOk()));
            row.put("note", StrUtil.blankToDefault(item.getNote(), ""));
            row.put("time", formatTime(item.getCreateTime()));
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> buildBeliefs(Context ctx) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (OmeInventoryBeliefDO item : ctx.beliefs) {
            OmeHomeDO home = ctx.homeMap.get(item.getHomeId());
            OmeFridgeSessionDO session = item.getLastSeenSessionId() == null ? null : ctx.sessionMap.get(item.getLastSeenSessionId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", "BL-" + String.format("%02d", item.getId()));
            row.put("home", home == null ? "" : home.getName());
            row.put("user", ownerName(ctx, item.getHomeId()));
            row.put("userId", ownerUserId(ctx, item.getHomeId()));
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
            OmeDeviceDO device = item.getDeviceId() == null ? null : ctx.deviceMap.get(item.getDeviceId());
            OmeFridgeSessionDO session = item.getSessionId() == null ? null : ctx.sessionMap.get(item.getSessionId());
            OmeHomeDO home = device != null && device.getHomeId() != null
                    ? ctx.homeMap.get(device.getHomeId())
                    : (session != null && session.getHomeId() != null ? ctx.homeMap.get(session.getHomeId())
                    : homeOfUser(ctx, item.getUserId()));
            Map<String, Object> row = new LinkedHashMap<>();
            MemberUserDO speaker = item.getUserId() == null ? null : ctx.userMap.get(item.getUserId());
            row.put("id", "VI-" + item.getId());
            row.put("user", speaker != null ? displayName(speaker) : ownerName(ctx, home == null ? null : home.getId()));
            row.put("userId", item.getUserId() != null ? item.getUserId() : (home == null ? null : home.getOwnerUserId()));
            row.put("device", device == null ? "" : device.getSn());
            row.put("session", session == null ? "—" : session.getSessionNo());
            row.put("asr", item.getAsrText());
            row.put("intent", displayVoiceIntent(item.getIntent()));
            row.put("tools", joinTools(item.getToolsJson()));
            row.put("reply", item.getResponseText());
            row.put("latency", item.getLatencyMs());
            row.put("confirm", Boolean.TRUE.equals(item.getConfirmed()) ? "已确认" : "待用户确认");
            row.put("result", displayVoiceResult(item.getResult()));
            row.put("time", formatTime(item.getCreateTime()));
            list.add(row);
        }
        return list;
    }

    private Map<String, Object> buildPipeline(Context ctx) {
        List<OmePipelineJobDO> jobs = pipelineJobMapper.selectList();
        List<OmePipelineDlqDO> dead = pipelineDlqMapper.selectList();
        long queue = jobs.stream().filter(item -> "queued".equals(item.getStatus()) || "processing".equals(item.getStatus())).count();
        long retry = jobs.stream().filter(item -> "retry".equals(item.getStatus())).count();
        Map<String, Object> pipeline = new LinkedHashMap<>();
        pipeline.put("model", "vision-1.8.2");
        pipeline.put("asr", "asr-2.1.0");
        pipeline.put("queue", queue);
        pipeline.put("avg", averageDurationText(jobs));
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
            OmeFridgeSessionDO session = item.getSessionId() == null ? null : ctx.sessionMap.get(item.getSessionId());
            Long homeId = session == null ? null : session.getHomeId();
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", item.getJobNo());
            row.put("session", item.getSessionNo());
            row.put("user", ownerName(ctx, homeId));
            row.put("userId", ownerUserId(ctx, homeId));
            row.put("stage", displayStage(item.getStage()));
            row.put("status", displayJobStatus(item.getStatus()));
            row.put("model", StrUtil.blankToDefault(item.getModelVersion(), "—"));
            row.put("cost", displayDurationMs(item.getDurationMs()));
            row.put("time", formatTime(item.getCreateTime()));
            jobRows.add(row);
        }
        pipeline.put("jobs", jobRows);
        List<Map<String, Object>> deadRows = new ArrayList<>();
        for (OmePipelineDlqDO item : dead) {
            OmeFridgeSessionDO session = item.getSessionId() == null ? null : ctx.sessionMap.get(item.getSessionId());
            Long homeId = session == null ? null : session.getHomeId();
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", item.getDlqNo());
            row.put("session", item.getSessionNo());
            row.put("user", ownerName(ctx, homeId));
            row.put("userId", ownerUserId(ctx, homeId));
            row.put("reason", item.getReason());
            row.put("retry", item.getRetryCount());
            row.put("time", formatTime(item.getCreateTime()));
            deadRows.add(row);
        }
        pipeline.put("dead", deadRows);
        return pipeline;
    }

    private List<Map<String, Object>> buildStaff() {
        return rbacService.getStaffList();
    }

    private void addLog(String action, String detail) {
        Long actorId = SecurityFrameworkUtils.getLoginUserId();
        String actor = StrUtil.blankToDefault(SecurityFrameworkUtils.getLoginUserNickname(), "系统管理员");
        String ip = null;
        try {
            ip = ServletUtils.getClientIP();
        } catch (Exception ignored) {
            // 异步或测试上下文无 HTTP 请求时不记录 IP
        }
        opsLogMapper.insert(OmeOpsLogDO.builder()
                .actor(actor)
                .actorId(actorId)
                .ip(ip)
                .action(action)
                .detail(detail)
                .result("success")
                .build());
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

    private String ownerName(Context ctx, Long homeId) {
        OmeHomeDO home = homeId == null ? null : ctx.homeMap.get(homeId);
        if (home == null) {
            return "未绑定";
        }
        return StrUtil.blankToDefault(displayName(ctx.userMap.get(home.getOwnerUserId())), "未绑定");
    }

    /** 家庭户主账号编号（家庭空间类数据的所属账号） */
    private Long ownerUserId(Context ctx, Long homeId) {
        OmeHomeDO home = homeId == null ? null : ctx.homeMap.get(homeId);
        return home == null ? null : home.getOwnerUserId();
    }

    /** 账号关联的家庭空间：优先取其作为户主或成员的家庭 */
    private OmeHomeDO homeOfUser(Context ctx, Long userId) {
        if (userId == null || ctx.homesByUser == null) {
            return null;
        }
        List<OmeHomeDO> homes = ctx.homesByUser.get(userId);
        return CollUtil.isEmpty(homes) ? null : homes.get(0);
    }

    /** 设备所属账号：优先取绑定时记录的 user_id，兼容历史数据回退到户主 */
    private Long accountUserId(Context ctx, OmeDeviceDO device) {
        if (device == null) {
            return null;
        }
        if (device.getUserId() != null) {
            return device.getUserId();
        }
        return ownerUserId(ctx, device.getHomeId());
    }

    /** 观测记录所属家庭：由会话派生，回退到设备 */
    private Long observationHomeId(Context ctx, OmeObservationDO item) {
        if (item.getSessionId() != null) {
            OmeFridgeSessionDO session = ctx.sessionMap.get(item.getSessionId());
            if (session != null && session.getHomeId() != null) {
                return session.getHomeId();
            }
        }
        OmeDeviceDO device = item.getDeviceId() == null ? null : ctx.deviceMap.get(item.getDeviceId());
        return device == null ? null : device.getHomeId();
    }

    /** 待确认任务所属家庭：由会话、信念或设备派生 */
    private Long clarificationHomeId(Context ctx, OmeClarificationDO item) {
        if (item.getSessionId() != null) {
            OmeFridgeSessionDO session = ctx.sessionMap.get(item.getSessionId());
            if (session != null && session.getHomeId() != null) {
                return session.getHomeId();
            }
        }
        if (item.getBeliefId() != null) {
            OmeInventoryBeliefDO belief = ctx.beliefMap.get(item.getBeliefId());
            if (belief != null && belief.getHomeId() != null) {
                return belief.getHomeId();
            }
        }
        OmeDeviceDO device = item.getDeviceId() == null ? null : ctx.deviceMap.get(item.getDeviceId());
        return device == null ? null : device.getHomeId();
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
            case "lens_dirty" -> "镜头洁净度";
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
        if ("pending".equals(status)) {
            return "待检测";
        }
        return "需复检";
    }

    private OmeFridgeSessionDO latestSessionOf(Context ctx, Long deviceId) {
        OmeFridgeSessionDO latest = null;
        for (OmeFridgeSessionDO session : ctx.sessions) {
            if (!deviceId.equals(session.getDeviceId())) {
                continue;
            }
            if (latest == null || (session.getOpenedAt() != null
                    && (latest.getOpenedAt() == null || session.getOpenedAt().isAfter(latest.getOpenedAt())))) {
                latest = session;
            }
        }
        return latest;
    }

    private String displayPowerSource(String powerSource) {
        if ("battery".equals(powerSource)) {
            return "电池供电";
        }
        return "USB 常供电";
    }

    private String displayWifi(Integer rssi, boolean online) {
        if (!online) {
            return "离线";
        }
        if (rssi == null) {
            return "良好";
        }
        if (rssi >= -60) {
            return "良好";
        }
        if (rssi >= -75) {
            return "一般";
        }
        return "较差";
    }

    private String displayLens(String lensStatus) {
        if ("slightly_dirty".equals(lensStatus)) {
            return "轻微油污";
        }
        if ("dirty".equals(lensStatus)) {
            return "重度污渍";
        }
        if ("unknown".equals(lensStatus)) {
            return "未知";
        }
        return "洁净";
    }

    private String displayQuality(String code) {
        if (code == null) {
            return "未知";
        }
        return switch (code) {
            case "normal" -> "正常";
            case "dirty" -> "轻微油污";
            case "abnormal" -> "异常";
            case "unknown" -> "未知";
            default -> code;
        };
    }

    private String displayInstallResult(String result, Boolean cameraOk) {
        if (result == null) {
            return Boolean.TRUE.equals(cameraOk) ? "通过" : "未通过";
        }
        return switch (result) {
            case "pass" -> "通过";
            case "fail" -> "未通过";
            case "recheck" -> "需复检";
            default -> result;
        };
    }

    private String displayMediaStatus(String mediaStatus) {
        if (mediaStatus == null) {
            return "—";
        }
        return switch (mediaStatus) {
            case "uploading" -> "直传对象存储";
            case "deleted" -> "识别后已删除";
            case "uploaded" -> "已上传";
            case "none" -> "未上传";
            default -> mediaStatus;
        };
    }

    private String displayTicketStatus(String status) {
        if (status == null) {
            return "待处理";
        }
        return switch (status) {
            case "open" -> "待处理";
            case "processing" -> "处理中";
            case "done" -> "已完成";
            default -> status;
        };
    }

    private String displayCorrectionStatus(String status) {
        if (status == null) {
            return "待审核";
        }
        return switch (status) {
            case "pending" -> "待审核";
            case "adopted" -> "已回流训练集";
            default -> status;
        };
    }

    private String displayFirmwareStatus(String status) {
        if (status == null) {
            return "灰度中";
        }
        return switch (status) {
            case "gray" -> "灰度中";
            case "full" -> "已全量";
            default -> status;
        };
    }

    private String displayOrderJump(String status) {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case "pending" -> "待跳转";
            case "done" -> "已跳转";
            case "cancelled" -> "已取消";
            default -> status;
        };
    }

    private String displayOrderVerify(String status) {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case "unverified" -> "未核销";
            case "pending_arrival" -> "待到货";
            case "pending_ship" -> "待发货";
            case "verified" -> "已核销";
            default -> status;
        };
    }

    private String displayCorrectionSource(String source) {
        if (source == null) {
            return "";
        }
        return switch (source) {
            case "user" -> "用户点选确认";
            case "app_rename" -> "App 改名";
            case "voice" -> "语音短答";
            case "ops" -> "运营修正";
            default -> source;
        };
    }

    private String displayVoiceIntent(String intent) {
        if (intent == null) {
            return "";
        }
        return switch (intent) {
            case "clarify_confirm" -> "澄清确认";
            case "dish_check" -> "点菜判断";
            case "restock_confirm" -> "确认补货";
            case "inventory_query" -> "查询食材";
            case "recommend_meal" -> "今日搭配";
            case "device_control" -> "设备控制";
            case "delete_record" -> "删除记录";
            case "degraded" -> "配额降级";
            default -> intent;
        };
    }

    private String displayPrivacyTarget(OmePrivacyAuditDO item) {
        String typeLabel = switch (StrUtil.blankToDefault(item.getTargetType(), "")) {
            case "session" -> "会话";
            case "device" -> "设备";
            case "user" -> "用户";
            case "home" -> "家庭";
            case "console" -> "运营后台";
            default -> StrUtil.blankToDefault(item.getTargetType(), "");
        };
        if (StrUtil.isBlank(item.getTargetId())) {
            return StrUtil.blankToDefault(typeLabel, "—");
        }
        return StrUtil.isBlank(typeLabel) ? item.getTargetId() : typeLabel + " " + item.getTargetId();
    }

    private String displayVoiceResult(String result) {
        if (result == null) {
            return "";
        }
        return switch (result) {
            case "written_back" -> "已写回食材状态";
            case "awaiting_confirm" -> "等待口头确认";
            case "list_updated" -> "清单已更新";
            case "broadcast" -> "已播报";
            case "quota_degraded" -> "配额降级";
            case "command_sent" -> "指令已下发";
            case "delete_denied" -> "未执行删除";
            case "timeout_fallback" -> "超时兜底";
            case "failed" -> "处理失败";
            default -> result;
        };
    }

    private String displayJobStatus(String status) {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case "queued" -> "排队中";
            case "processing" -> "处理中";
            case "done" -> "已完成";
            case "retry" -> "失败待重试";
            case "failed" -> "失败";
            default -> status;
        };
    }

    private String displayStage(String stage) {
        if (stage == null) {
            return "";
        }
        return switch (stage) {
            case "wait_retry" -> "等待重试";
            case "media_upload" -> "等待媒体上传";
            case "format_check" -> "格式校验";
            case "frame_extract" -> "抽帧";
            case "detect" -> "目标检测";
            case "classify" -> "分类与包装识别";
            case "frame_fusion" -> "跨帧融合";
            case "state_diff" -> "状态对比";
            default -> stage;
        };
    }

    private String displayPrice(BigDecimal price, String billingCycle) {
        if (price == null) {
            return "硬件内含";
        }
        String number = price.stripTrailingZeros().toPlainString();
        if ("month".equals(billingCycle)) {
            return number + " 元/月";
        }
        if ("none".equals(billingCycle)) {
            return number + " 元";
        }
        return number + " 元/年";
    }

    private String displayAlertDetail(OmeAlertEventDO alert) {
        try {
            Map<String, Object> payload = JsonUtils.parseMap(alert.getPayloadJson());
            if (payload != null) {
                Object detail = payload.get("detail");
                if (detail != null && StrUtil.isNotBlank(String.valueOf(detail))) {
                    return String.valueOf(detail);
                }
                Object label = payload.get("label");
                if (label != null && StrUtil.isNotBlank(String.valueOf(label))) {
                    return displayAlertType(alert.getType()) + "：" + label;
                }
                Object name = payload.get("name");
                if (name != null && StrUtil.isNotBlank(String.valueOf(name))) {
                    return name + " 异常";
                }
            }
        } catch (Exception ignored) {
            // 载荷不是合法 JSON 时退回按类型展示
        }
        return StrUtil.blankToDefault(displayAlertType(alert.getType()), "—");
    }

    private String joinOptions(String optionsJson) {
        if (StrUtil.isBlank(optionsJson)) {
            return "";
        }
        try {
            List<String> options = JsonUtils.parseArray(optionsJson, String.class);
            return options == null ? optionsJson : String.join(" / ", options);
        } catch (Exception ignored) {
            return optionsJson;
        }
    }

    private String displayDurationMs(Integer durationMs) {
        if (durationMs == null) {
            return "—";
        }
        return String.format("%.1f 秒", durationMs / 1000.0);
    }

    private String averageDurationText(List<OmePipelineJobDO> jobs) {
        java.util.OptionalDouble avg = jobs.stream()
                .map(OmePipelineJobDO::getDurationMs)
                .filter(item -> item != null && item > 0)
                .mapToInt(Integer::intValue)
                .average();
        if (avg.isEmpty()) {
            return "—";
        }
        return String.format("%.1f 秒", avg.getAsDouble() / 1000.0);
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
        int high = omeProperties.getConfidence().getHigh();
        int mid = omeProperties.getConfidence().getMid();
        if (conf >= high) {
            return "高置信静默入库";
        }
        if (conf >= mid) {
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
        private Map<Long, OmeDeviceShadowDO> shadowMap;
        private List<OmeDeviceSettingDO> deviceSettings;
        private Map<Long, OmeDeviceSettingDO> deviceSettingMap;
        private List<OmeFridgeSessionDO> sessions;
        private Map<Long, OmeFridgeSessionDO> sessionMap;
        private List<OmeObservationDO> observations;
        private Map<Long, Long> observationCountBySession;
        private List<OmeInventoryBeliefDO> beliefs;
        private Map<Long, OmeInventoryBeliefDO> beliefMap;
        private List<OmeFridgeModelDO> fridgeModels;
        private Map<Long, OmeFridgeModelDO> fridgeModelMap;
        private Map<Long, List<OmeOrderItemDO>> orderItemMap;
        private List<MemberUserDO> users;
        private Map<Long, MemberUserDO> userMap;
        private List<OmeSubscriptionDO> subscriptions;
        /** 订阅编号 -> 订阅项目 */
        private Map<Long, List<OmeSubscriptionItemDO>> subscriptionItemMap;
        private List<OmeAlertEventDO> alerts;
        /** 账号 -> 关联家庭列表（户主或有效成员） */
        private Map<Long, List<OmeHomeDO>> homesByUser;
    }
}

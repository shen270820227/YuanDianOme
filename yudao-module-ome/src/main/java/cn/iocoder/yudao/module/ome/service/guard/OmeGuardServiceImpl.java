package cn.iocoder.yudao.module.ome.service.guard;

import cn.iocoder.yudao.module.ome.dal.dataobject.guard.OmeAlertEventDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.home.OmeHomeDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.observation.OmeObservationDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.session.OmeFridgeSessionDO;
import cn.iocoder.yudao.module.ome.dal.mysql.guard.OmeAlertEventMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.observation.OmeObservationMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.session.OmeFridgeSessionMapper;
import cn.iocoder.yudao.module.ome.service.admin.OmeOpsSettingService;
import cn.iocoder.yudao.module.ome.service.home.OmeHomeService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class OmeGuardServiceImpl implements OmeGuardService {

    @Resource
    private OmeHomeService homeService;
    @Resource
    private OmeFridgeSessionMapper sessionMapper;
    @Resource
    private OmeAlertEventMapper alertEventMapper;
    @Resource
    private OmeObservationMapper observationMapper;
    @Resource
    private OmeOpsSettingService opsSettingService;

    @Override
    public Map<String, Object> careSummary(Long userId, Long homeId) {
        Long resolved = resolveHomeId(userId, homeId);
        homeService.validateHomeAccess(userId, resolved);
        OmeFridgeSessionDO latest = sessionMapper.selectLatestByHomeId(resolved);
        boolean signalOnly = opsSettingService.isCareSignalOnlyEnabled();
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("homeId", resolved);
        summary.put("signal", latest == null ? "长期未更新" : "有更新");
        summary.put("lastSessionAt", latest != null ? latest.getOpenedAt() : null);
        summary.put("onlyStructuredSignal", signalOnly);
        if (signalOnly) {
            summary.put("privacy", "只返回结构化活动信号，不下发视频");
            return summary;
        }
        // 关闭“仅结构化信号”后，允许返回最近一次开门会话与识别摘要（仍不下发视频与原片）
        summary.put("privacy", "允许返回最近识别摘要，不下发视频与原片");
        if (latest != null) {
            Map<String, Object> session = new LinkedHashMap<>();
            session.put("sessionNo", latest.getSessionNo());
            session.put("zone", latest.getZone());
            session.put("status", latest.getStatus());
            session.put("openedAt", latest.getOpenedAt());
            session.put("closedAt", latest.getClosedAt());
            summary.put("lastSession", session);
            List<Map<String, Object>> observations = observationMapper.selectListBySessionId(latest.getId()).stream()
                    .filter(item -> item.getName() != null)
                    .limit(5)
                    .map(this::observationSummary)
                    .toList();
            summary.put("observations", observations);
        }
        return summary;
    }

    private Map<String, Object> observationSummary(OmeObservationDO item) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("name", item.getName());
        row.put("displayName", item.getName());
        row.put("zone", item.getZone());
        row.put("confidence", item.getConfidence());
        row.put("time", item.getCreateTime());
        return row;
    }

    @Override
    public List<OmeAlertEventDO> listAlerts(Long userId, Long homeId, LocalDateTime since) {
        Long resolved = resolveHomeId(userId, homeId);
        homeService.validateHomeAccess(userId, resolved);
        return alertEventMapper.selectListByHomeIdSince(resolved, since);
    }

    private Long resolveHomeId(Long userId, Long homeId) {
        if (homeId != null) {
            return homeId;
        }
        List<OmeHomeDO> homes = homeService.getHomeListByUserId(userId);
        return homes.isEmpty() ? null : homes.get(0).getId();
    }
}

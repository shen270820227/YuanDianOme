package cn.iocoder.yudao.module.ome.service.guard;

import cn.iocoder.yudao.module.ome.dal.dataobject.guard.OmeAlertEventDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.home.OmeHomeDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.session.OmeFridgeSessionDO;
import cn.iocoder.yudao.module.ome.dal.mysql.guard.OmeAlertEventMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.session.OmeFridgeSessionMapper;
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

    @Override
    public Map<String, Object> careSummary(Long userId, Long homeId) {
        Long resolved = resolveHomeId(userId, homeId);
        homeService.validateHomeAccess(userId, resolved);
        OmeFridgeSessionDO latest = sessionMapper.selectLatestByHomeId(resolved);
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("homeId", resolved);
        summary.put("signal", latest == null ? "长期未更新" : "有更新");
        summary.put("lastSessionAt", latest != null ? latest.getOpenedAt() : null);
        summary.put("privacy", "只返回结构化活动信号，不下发视频");
        return summary;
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
        return homes.get(0).getId();
    }
}

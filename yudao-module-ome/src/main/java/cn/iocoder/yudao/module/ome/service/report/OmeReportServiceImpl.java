package cn.iocoder.yudao.module.ome.service.report;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.ome.dal.dataobject.home.OmeHomeDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.report.OmeReportDO;
import cn.iocoder.yudao.module.ome.dal.mysql.report.OmeReportMapper;
import cn.iocoder.yudao.module.ome.service.home.OmeHomeService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class OmeReportServiceImpl implements OmeReportService {

    @Resource
    private OmeReportMapper reportMapper;
    @Resource
    private OmeHomeService homeService;

    @Override
    public OmeReportDO getLatest(Long userId, Long homeId, String type) {
        Long resolved = homeId;
        if (resolved == null) {
            List<OmeHomeDO> homes = homeService.getHomeListByUserId(userId);
            if (homes.isEmpty()) {
                return null;
            }
            resolved = homes.get(0).getId();
        }
        homeService.validateHomeAccess(userId, resolved);
        OmeReportDO report = reportMapper.selectLatest(resolved, type);
        if (report != null) {
            return report;
        }
        report = OmeReportDO.builder()
                .homeId(resolved)
                .type(type)
                .period(type)
                .payloadJson(JsonUtils.toJsonString(Map.of(
                        "note", "报表骨架，后续按消耗/浪费流水批处理生成",
                        "coverage", "仅冷藏门/前区，未覆盖区域不计入精确盘点"
                )))
                .generatedAt(LocalDateTime.now())
                .build();
        reportMapper.insert(report);
        return report;
    }
}

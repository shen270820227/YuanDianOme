package cn.iocoder.yudao.module.ome.service.report;

import cn.iocoder.yudao.module.ome.dal.dataobject.report.OmeReportDO;

public interface OmeReportService {

    OmeReportDO getLatest(Long userId, Long homeId, String type);
}

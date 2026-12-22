package cn.iocoder.yudao.module.ome.service.guard;

import cn.iocoder.yudao.module.ome.dal.dataobject.guard.OmeAlertEventDO;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface OmeGuardService {

    Map<String, Object> careSummary(Long userId, Long homeId);

    List<OmeAlertEventDO> listAlerts(Long userId, Long homeId, LocalDateTime since);
}

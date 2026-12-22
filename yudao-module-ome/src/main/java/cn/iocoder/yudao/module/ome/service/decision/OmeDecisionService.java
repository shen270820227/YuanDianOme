package cn.iocoder.yudao.module.ome.service.decision;

import java.util.List;
import java.util.Map;

public interface OmeDecisionService {

    List<Map<String, Object>> dailySuggestions(Long userId, Long homeId);

    Map<String, Object> checkDish(Long userId, Long homeId, String dishName);
}

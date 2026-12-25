package cn.iocoder.yudao.module.ome.service.decision;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.ome.dal.dataobject.home.OmeHomeDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.inventory.OmeInventoryBeliefDO;
import cn.iocoder.yudao.module.ome.service.home.OmeHomeService;
import cn.iocoder.yudao.module.ome.service.inventory.OmeInventoryBeliefService;
import cn.iocoder.yudao.module.ome.service.ops.OmeQuotaService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class OmeDecisionServiceImpl implements OmeDecisionService {

    private static final Map<String, List<String>> DISH_INGREDIENTS = Map.of(
            "辣椒炒肉", List.of("猪肉", "辣椒", "蒜"),
            "番茄炒蛋", List.of("番茄", "鸡蛋"),
            "青菜豆腐汤", List.of("青菜", "豆腐")
    );

    @Resource
    private OmeInventoryBeliefService inventoryBeliefService;
    @Resource
    private OmeHomeService homeService;
    @Resource
    private OmeQuotaService quotaService;

    @Override
    public List<Map<String, Object>> dailySuggestions(Long userId, Long homeId) {
        Long resolvedHomeId = resolveHomeId(userId, homeId);
        if (resolvedHomeId == null) {
            return List.of();
        }
        // 菜谱生成配额：超限后降级返回本地模板答案
        if (!quotaService.consume(resolvedHomeId, "recipe")) {
            List<Map<String, Object>> fallback = new ArrayList<>();
            fallback.add(Map.of(
                    "title", "本月菜谱生成配额已用尽，已降级为本地模板答案",
                    "reason", "下月自动恢复，或查看冰箱现有食材",
                    "confidence", 0
            ));
            return fallback;
        }
        List<OmeInventoryBeliefDO> inventory = inventoryBeliefService.getInventory(userId, resolvedHomeId, null);
        List<Map<String, Object>> result = new ArrayList<>();
        inventory.stream()
                .filter(item -> item.getExpireAt() != null)
                .limit(3)
                .forEach(item -> result.add(Map.of(
                        "title", "临期优先：" + item.getName(),
                        "reason", "按现有食材与效期给出搭配建议",
                        "confidence", item.getConfidence()
                )));
        if (result.isEmpty()) {
            result.add(Map.of("title", "先确认冰箱里有什么", "reason", "信念状态不足时不强行推荐", "confidence", 0));
        }
        return result;
    }

    @Override
    public Map<String, Object> checkDish(Long userId, Long homeId, String dishName) {
        Long resolvedHomeId = resolveHomeId(userId, homeId);
        List<String> needed = DISH_INGREDIENTS.getOrDefault(StrUtil.blankToDefault(dishName, ""), List.of());
        Set<String> have = inventoryBeliefService.getInventory(userId, resolvedHomeId, null).stream()
                .map(OmeInventoryBeliefDO::getName)
                .collect(Collectors.toSet());
        List<String> present = needed.stream().filter(have::contains).toList();
        List<String> missing = needed.stream().filter(name -> !have.contains(name)).toList();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("dish", dishName);
        result.put("needed", needed);
        result.put("present", present);
        result.put("missing", missing);
        result.put("note", "基于 InventoryBelief，未覆盖区域不视为没有");
        return result;
    }

    private Long resolveHomeId(Long userId, Long homeId) {
        if (homeId != null) {
            return homeId;
        }
        List<OmeHomeDO> homes = homeService.getHomeListByUserId(userId);
        return homes.isEmpty() ? null : homes.get(0).getId();
    }
}

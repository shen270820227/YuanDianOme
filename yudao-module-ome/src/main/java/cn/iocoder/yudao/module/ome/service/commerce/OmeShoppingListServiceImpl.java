package cn.iocoder.yudao.module.ome.service.commerce;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.module.ome.dal.dataobject.commerce.OmeShoppingItemDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.commerce.OmeShoppingListDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.home.OmeHomeDO;
import cn.iocoder.yudao.module.ome.dal.mysql.commerce.OmeShoppingItemMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.commerce.OmeShoppingListMapper;
import cn.iocoder.yudao.module.ome.enums.OmeEventTopicConstants;
import cn.iocoder.yudao.module.ome.service.event.OmeDomainEventPublisher;
import cn.iocoder.yudao.module.ome.service.home.OmeHomeService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class OmeShoppingListServiceImpl implements OmeShoppingListService {

    @Resource
    private OmeShoppingListMapper shoppingListMapper;
    @Resource
    private OmeShoppingItemMapper shoppingItemMapper;
    @Resource
    private OmeHomeService homeService;
    @Resource
    private OmeDomainEventPublisher eventPublisher;

    @Override
    public Map<String, Object> getCurrent(Long userId, Long homeId) {
        Long resolved = resolveHomeId(userId, homeId);
        homeService.validateHomeAccess(userId, resolved);
        OmeShoppingListDO list = shoppingListMapper.selectOpenByHomeId(resolved);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", list);
        result.put("items", list == null ? List.of() : shoppingItemMapper.selectListByListId(list.getId()));
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OmeShoppingListDO generate(Long userId, Long homeId, List<String> missing) {
        Long resolved = resolveHomeId(userId, homeId);
        homeService.validateHomeAccess(userId, resolved);
        OmeShoppingListDO list = shoppingListMapper.selectOpenByHomeId(resolved);
        if (list == null) {
            list = OmeShoppingListDO.builder().homeId(resolved).userId(userId).status("open").build();
            shoppingListMapper.insert(list);
        }
        if (CollUtil.isNotEmpty(missing)) {
            for (String name : missing) {
                shoppingItemMapper.insert(OmeShoppingItemDO.builder()
                        .listId(list.getId())
                        .name(name)
                        .quantity(BigDecimal.ONE)
                        .unit("份")
                        .source("dish")
                        .checked(false)
                        .build());
            }
        }
        eventPublisher.publish(OmeEventTopicConstants.SHOPPING_LIST_UPDATED, null, Map.of("listId", list.getId()));
        return list;
    }

    @Override
    public void addItem(Long userId, Long homeId, String name) {
        generate(userId, homeId, List.of(name));
    }

    private Long resolveHomeId(Long userId, Long homeId) {
        if (homeId != null) {
            return homeId;
        }
        List<OmeHomeDO> homes = homeService.getHomeListByUserId(userId);
        return homes.isEmpty() ? null : homes.get(0).getId();
    }
}

package cn.iocoder.yudao.module.ome.service.commerce;

import cn.iocoder.yudao.module.ome.dal.dataobject.commerce.OmeShoppingItemDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.commerce.OmeShoppingListDO;

import java.util.List;
import java.util.Map;

public interface OmeShoppingListService {

    Map<String, Object> getCurrent(Long userId, Long homeId);

    OmeShoppingListDO generate(Long userId, Long homeId, List<String> missing);

    void addItem(Long userId, Long homeId, String name);
}

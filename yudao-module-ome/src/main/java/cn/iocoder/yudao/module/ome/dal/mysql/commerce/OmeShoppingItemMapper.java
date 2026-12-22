package cn.iocoder.yudao.module.ome.dal.mysql.commerce;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.ome.dal.dataobject.commerce.OmeShoppingItemDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface OmeShoppingItemMapper extends BaseMapperX<OmeShoppingItemDO> {

    default List<OmeShoppingItemDO> selectListByListId(Long listId) {
        return selectList(OmeShoppingItemDO::getListId, listId);
    }
}

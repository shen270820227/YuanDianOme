package cn.iocoder.yudao.module.ome.dal.mysql.commerce;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.ome.dal.dataobject.commerce.OmeShoppingListDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OmeShoppingListMapper extends BaseMapperX<OmeShoppingListDO> {

    default OmeShoppingListDO selectOpenByHomeId(Long homeId) {
        return selectOne(new LambdaQueryWrapperX<OmeShoppingListDO>()
                .eq(OmeShoppingListDO::getHomeId, homeId)
                .eq(OmeShoppingListDO::getStatus, "open")
                .orderByDesc(OmeShoppingListDO::getId)
                .last("LIMIT 1"));
    }
}

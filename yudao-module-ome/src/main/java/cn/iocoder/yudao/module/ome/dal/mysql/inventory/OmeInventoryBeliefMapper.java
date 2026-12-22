package cn.iocoder.yudao.module.ome.dal.mysql.inventory;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.ome.dal.dataobject.inventory.OmeInventoryBeliefDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface OmeInventoryBeliefMapper extends BaseMapperX<OmeInventoryBeliefDO> {

    default List<OmeInventoryBeliefDO> selectListByHomeId(Long homeId, String filter) {
        LambdaQueryWrapperX<OmeInventoryBeliefDO> wrapper = new LambdaQueryWrapperX<OmeInventoryBeliefDO>()
                .eq(OmeInventoryBeliefDO::getHomeId, homeId)
                .orderByDesc(OmeInventoryBeliefDO::getId);
        wrapper.in(OmeInventoryBeliefDO::getStatus, "active", "pending_confirm");
        if ("pending".equals(filter)) {
            wrapper.eq(OmeInventoryBeliefDO::getStatus, "pending_confirm");
        } else if ("expiring".equals(filter)) {
            wrapper.le(OmeInventoryBeliefDO::getExpireAt, LocalDateTime.now().plusDays(2));
        }
        return selectList(wrapper);
    }

    default OmeInventoryBeliefDO selectActiveByHomeIdAndName(Long homeId, String name) {
        LambdaQueryWrapperX<OmeInventoryBeliefDO> wrapper = new LambdaQueryWrapperX<OmeInventoryBeliefDO>()
                .eq(OmeInventoryBeliefDO::getHomeId, homeId)
                .eq(OmeInventoryBeliefDO::getName, name)
                .orderByDesc(OmeInventoryBeliefDO::getId)
                .last("LIMIT 1");
        wrapper.in(OmeInventoryBeliefDO::getStatus, "active", "pending_confirm");
        return selectOne(wrapper);
    }
}

package cn.iocoder.yudao.module.ome.dal.mysql.order;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.ome.dal.dataobject.order.OmeOrderItemDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

@Mapper
public interface OmeOrderItemMapper extends BaseMapperX<OmeOrderItemDO> {

    default List<OmeOrderItemDO> selectListByOrderId(Long orderId) {
        return selectList(OmeOrderItemDO::getOrderId, orderId);
    }

    default List<OmeOrderItemDO> selectListByOrderIds(Collection<Long> orderIds) {
        return selectList(new LambdaQueryWrapperX<OmeOrderItemDO>()
                .in(OmeOrderItemDO::getOrderId, orderIds));
    }
}

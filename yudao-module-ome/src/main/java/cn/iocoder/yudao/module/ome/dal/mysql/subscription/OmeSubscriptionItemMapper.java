package cn.iocoder.yudao.module.ome.dal.mysql.subscription;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.ome.dal.dataobject.subscription.OmeSubscriptionItemDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Mapper
public interface OmeSubscriptionItemMapper extends BaseMapperX<OmeSubscriptionItemDO> {

    default List<OmeSubscriptionItemDO> selectListBySubscriptionIds(Collection<Long> subscriptionIds) {
        if (subscriptionIds == null || subscriptionIds.isEmpty()) {
            return Collections.emptyList();
        }
        return selectList(new LambdaQueryWrapperX<OmeSubscriptionItemDO>()
                .in(OmeSubscriptionItemDO::getSubscriptionId, subscriptionIds)
                .orderByAsc(OmeSubscriptionItemDO::getId));
    }

    default List<OmeSubscriptionItemDO> selectListBySubscriptionId(Long subscriptionId) {
        if (subscriptionId == null) {
            return Collections.emptyList();
        }
        return selectListBySubscriptionIds(Collections.singletonList(subscriptionId));
    }

}

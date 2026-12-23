package cn.iocoder.yudao.module.ome.dal.mysql.subscription;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.ome.dal.dataobject.subscription.OmeSubscriptionDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Mapper
public interface OmeSubscriptionMapper extends BaseMapperX<OmeSubscriptionDO> {

    default OmeSubscriptionDO selectLatestByUserId(Long userId) {
        return selectOne(new LambdaQueryWrapperX<OmeSubscriptionDO>()
                .eq(OmeSubscriptionDO::getUserId, userId)
                .orderByDesc(OmeSubscriptionDO::getId)
                .last("LIMIT 1"));
    }

    default List<OmeSubscriptionDO> selectListByDeviceIds(Collection<Long> deviceIds) {
        if (deviceIds == null || deviceIds.isEmpty()) {
            return Collections.emptyList();
        }
        return selectList(new LambdaQueryWrapperX<OmeSubscriptionDO>()
                .in(OmeSubscriptionDO::getDeviceId, deviceIds)
                .orderByDesc(OmeSubscriptionDO::getId));
    }

    default List<OmeSubscriptionDO> selectListByUserId(Long userId) {
        if (userId == null) {
            return Collections.emptyList();
        }
        return selectList(new LambdaQueryWrapperX<OmeSubscriptionDO>()
                .eq(OmeSubscriptionDO::getUserId, userId)
                .orderByDesc(OmeSubscriptionDO::getId));
    }

}

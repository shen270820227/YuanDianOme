package cn.iocoder.yudao.module.ome.dal.mysql.subscription;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.ome.dal.dataobject.subscription.OmeSubscriptionDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OmeSubscriptionMapper extends BaseMapperX<OmeSubscriptionDO> {

    default OmeSubscriptionDO selectLatestByUserId(Long userId) {
        return selectOne(new LambdaQueryWrapperX<OmeSubscriptionDO>()
                .eq(OmeSubscriptionDO::getUserId, userId)
                .orderByDesc(OmeSubscriptionDO::getId)
                .last("LIMIT 1"));
    }

}

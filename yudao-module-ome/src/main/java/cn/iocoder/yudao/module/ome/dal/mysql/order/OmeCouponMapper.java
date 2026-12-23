package cn.iocoder.yudao.module.ome.dal.mysql.order;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.ome.dal.dataobject.order.OmeCouponDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface OmeCouponMapper extends BaseMapperX<OmeCouponDO> {

    default List<OmeCouponDO> selectListByUserId(Long userId) {
        return selectList(new LambdaQueryWrapperX<OmeCouponDO>()
                .eq(OmeCouponDO::getUserId, userId)
                .orderByDesc(OmeCouponDO::getId));
    }
}

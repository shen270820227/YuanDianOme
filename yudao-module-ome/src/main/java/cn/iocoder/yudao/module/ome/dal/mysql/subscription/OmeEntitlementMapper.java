package cn.iocoder.yudao.module.ome.dal.mysql.subscription;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.ome.dal.dataobject.subscription.OmeEntitlementDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface OmeEntitlementMapper extends BaseMapperX<OmeEntitlementDO> {

    default List<OmeEntitlementDO> selectListByHomeId(Long homeId) {
        return selectList(OmeEntitlementDO::getHomeId, homeId);
    }
}

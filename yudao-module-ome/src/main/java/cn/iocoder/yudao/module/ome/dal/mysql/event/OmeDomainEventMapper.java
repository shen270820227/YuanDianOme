package cn.iocoder.yudao.module.ome.dal.mysql.event;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.ome.dal.dataobject.event.OmeDomainEventDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OmeDomainEventMapper extends BaseMapperX<OmeDomainEventDO> {

    default OmeDomainEventDO selectByEventId(String eventId) {
        return selectOne(OmeDomainEventDO::getEventId, eventId);
    }
}

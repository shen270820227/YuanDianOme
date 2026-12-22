package cn.iocoder.yudao.module.ome.dal.mysql.ops;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.ome.dal.dataobject.ops.OmeTicketDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OmeTicketMapper extends BaseMapperX<OmeTicketDO> {

    default OmeTicketDO selectByTicketNo(String ticketNo) {
        return selectOne(OmeTicketDO::getTicketNo, ticketNo);
    }
}

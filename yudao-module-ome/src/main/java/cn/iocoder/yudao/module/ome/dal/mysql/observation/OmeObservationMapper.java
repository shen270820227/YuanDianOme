package cn.iocoder.yudao.module.ome.dal.mysql.observation;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.ome.dal.dataobject.observation.OmeObservationDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface OmeObservationMapper extends BaseMapperX<OmeObservationDO> {

    default List<OmeObservationDO> selectListBySessionId(Long sessionId) {
        return selectList(OmeObservationDO::getSessionId, sessionId);
    }
}

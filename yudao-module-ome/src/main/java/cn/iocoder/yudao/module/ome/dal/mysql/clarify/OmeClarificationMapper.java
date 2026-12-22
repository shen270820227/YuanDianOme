package cn.iocoder.yudao.module.ome.dal.mysql.clarify;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.ome.dal.dataobject.clarify.OmeClarificationDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface OmeClarificationMapper extends BaseMapperX<OmeClarificationDO> {

    default List<OmeClarificationDO> selectPendingByHomeId(Long homeId) {
        return selectList(new LambdaQueryWrapperX<OmeClarificationDO>()
                .eq(OmeClarificationDO::getHomeId, homeId)
                .eq(OmeClarificationDO::getStatus, "pending")
                .orderByDesc(OmeClarificationDO::getId));
    }

    default Long selectPendingCountBySessionId(Long sessionId) {
        return selectCount(new LambdaQueryWrapperX<OmeClarificationDO>()
                .eq(OmeClarificationDO::getSessionId, sessionId)
                .eq(OmeClarificationDO::getStatus, "pending"));
    }
}

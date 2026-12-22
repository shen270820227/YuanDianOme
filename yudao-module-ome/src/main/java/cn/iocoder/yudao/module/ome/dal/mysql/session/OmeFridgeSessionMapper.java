package cn.iocoder.yudao.module.ome.dal.mysql.session;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.ome.dal.dataobject.session.OmeFridgeSessionDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OmeFridgeSessionMapper extends BaseMapperX<OmeFridgeSessionDO> {

    default OmeFridgeSessionDO selectBySessionNo(String sessionNo) {
        return selectOne(OmeFridgeSessionDO::getSessionNo, sessionNo);
    }

    default OmeFridgeSessionDO selectLatestByHomeId(Long homeId) {
        return selectOne(new LambdaQueryWrapperX<OmeFridgeSessionDO>()
                .eq(OmeFridgeSessionDO::getHomeId, homeId)
                .orderByDesc(OmeFridgeSessionDO::getId)
                .last("LIMIT 1"));
    }
}

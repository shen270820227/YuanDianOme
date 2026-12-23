package cn.iocoder.yudao.module.ome.dal.mysql.guard;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.ome.dal.dataobject.guard.OmeAlertEventDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface OmeAlertEventMapper extends BaseMapperX<OmeAlertEventDO> {

    default OmeAlertEventDO selectByAlertNo(String alertNo) {
        return selectOne(OmeAlertEventDO::getAlertNo, alertNo);
    }

    default List<OmeAlertEventDO> selectListByHomeIdSince(Long homeId, LocalDateTime since) {
        return selectList(new LambdaQueryWrapperX<OmeAlertEventDO>()
                .eq(OmeAlertEventDO::getHomeId, homeId)
                .geIfPresent(OmeAlertEventDO::getCreateTime, since)
                .orderByDesc(OmeAlertEventDO::getId));
    }

    default List<OmeAlertEventDO> selectOpenByDeviceIdAndType(Long deviceId, String type) {
        return selectList(new LambdaQueryWrapperX<OmeAlertEventDO>()
                .eq(OmeAlertEventDO::getDeviceId, deviceId)
                .eq(OmeAlertEventDO::getType, type)
                .in(OmeAlertEventDO::getStatus, List.of("open", "acked"))
                .orderByDesc(OmeAlertEventDO::getId));
    }
}

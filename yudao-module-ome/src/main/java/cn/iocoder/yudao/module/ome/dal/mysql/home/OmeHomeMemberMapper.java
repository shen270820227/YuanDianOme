package cn.iocoder.yudao.module.ome.dal.mysql.home;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.ome.dal.dataobject.home.OmeHomeMemberDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface OmeHomeMemberMapper extends BaseMapperX<OmeHomeMemberDO> {

    default List<OmeHomeMemberDO> selectListByUserId(Long userId) {
        return selectList(new LambdaQueryWrapperX<OmeHomeMemberDO>()
                .eq(OmeHomeMemberDO::getUserId, userId)
                .eq(OmeHomeMemberDO::getStatus, "active"));
    }

    default OmeHomeMemberDO selectByHomeIdAndUserId(Long homeId, Long userId) {
        return selectOne(new LambdaQueryWrapperX<OmeHomeMemberDO>()
                .eq(OmeHomeMemberDO::getHomeId, homeId)
                .eq(OmeHomeMemberDO::getUserId, userId)
                .eq(OmeHomeMemberDO::getStatus, "active"));
    }

    default List<OmeHomeMemberDO> selectListByHomeId(Long homeId) {
        return selectList(new LambdaQueryWrapperX<OmeHomeMemberDO>()
                .eq(OmeHomeMemberDO::getHomeId, homeId)
                .eq(OmeHomeMemberDO::getStatus, "active"));
    }

    default void deleteByUserId(Long userId) {
        delete(OmeHomeMemberDO::getUserId, userId);
    }

    default void deleteByHomeId(Long homeId) {
        delete(new LambdaQueryWrapperX<OmeHomeMemberDO>()
                .eq(OmeHomeMemberDO::getHomeId, homeId));
    }

}

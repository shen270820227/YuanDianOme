package cn.iocoder.yudao.module.ome.dal.mysql.message;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.ome.dal.dataobject.message.OmeMessageDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface OmeMessageMapper extends BaseMapperX<OmeMessageDO> {

    default List<OmeMessageDO> selectListByUserId(Long userId) {
        return selectList(new LambdaQueryWrapperX<OmeMessageDO>()
                .eq(OmeMessageDO::getUserId, userId)
                .orderByDesc(OmeMessageDO::getId));
    }

}

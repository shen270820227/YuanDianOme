package cn.iocoder.yudao.module.ome.dal.mysql.home;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.ome.controller.admin.home.vo.OmeHomePageReqVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.home.OmeHomeDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OmeHomeMapper extends BaseMapperX<OmeHomeDO> {

    default PageResult<OmeHomeDO> selectPage(OmeHomePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<OmeHomeDO>()
                .likeIfPresent(OmeHomeDO::getName, reqVO.getName())
                .eqIfPresent(OmeHomeDO::getOwnerUserId, reqVO.getOwnerUserId())
                .orderByDesc(OmeHomeDO::getId));
    }

}

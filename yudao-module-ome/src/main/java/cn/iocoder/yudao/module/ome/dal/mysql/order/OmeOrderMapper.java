package cn.iocoder.yudao.module.ome.dal.mysql.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.ome.controller.admin.order.vo.OmeOrderPageReqVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.order.OmeOrderDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface OmeOrderMapper extends BaseMapperX<OmeOrderDO> {

    default PageResult<OmeOrderDO> selectPage(OmeOrderPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<OmeOrderDO>()
                .eqIfPresent(OmeOrderDO::getUserId, reqVO.getUserId())
                .eqIfPresent(OmeOrderDO::getStatus, reqVO.getStatus())
                .likeIfPresent(OmeOrderDO::getOrderNo, reqVO.getOrderNo())
                .orderByDesc(OmeOrderDO::getId));
    }

    default OmeOrderDO selectByOrderNo(String orderNo) {
        return selectOne(OmeOrderDO::getOrderNo, orderNo);
    }

    default List<OmeOrderDO> selectListByUserId(Long userId) {
        return selectList(new LambdaQueryWrapperX<OmeOrderDO>()
                .eq(OmeOrderDO::getUserId, userId)
                .orderByDesc(OmeOrderDO::getId));
    }

}

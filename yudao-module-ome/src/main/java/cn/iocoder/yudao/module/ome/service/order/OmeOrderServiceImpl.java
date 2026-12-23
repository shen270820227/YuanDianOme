package cn.iocoder.yudao.module.ome.service.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.ome.controller.admin.order.vo.OmeOrderPageReqVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.order.OmeOrderDO;
import cn.iocoder.yudao.module.ome.dal.mysql.order.OmeOrderMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.ome.enums.ErrorCodeConstants.ORDER_NOT_EXISTS;

@Service
@Validated
public class OmeOrderServiceImpl implements OmeOrderService {

    @Resource
    private OmeOrderMapper orderMapper;

    @Override
    public PageResult<OmeOrderDO> getOrderPage(OmeOrderPageReqVO reqVO) {
        return orderMapper.selectPage(reqVO);
    }

    @Override
    public List<OmeOrderDO> getOrderList(Long userId) {
        return orderMapper.selectListByUserId(userId);
    }

    @Override
    public OmeOrderDO getOrder(Long userId, Long id) {
        OmeOrderDO order = orderMapper.selectById(id);
        if (order == null || !userId.equals(order.getUserId())) {
            throw exception(ORDER_NOT_EXISTS);
        }
        return order;
    }

    @Override
    public void updateStatus(Long userId, Long id, String status) {
        OmeOrderDO order = getOrder(userId, id);
        OmeOrderDO update = new OmeOrderDO();
        update.setId(order.getId());
        update.setStatus(status);
        orderMapper.updateById(update);
    }

}

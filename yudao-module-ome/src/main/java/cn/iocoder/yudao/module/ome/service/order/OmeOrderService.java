package cn.iocoder.yudao.module.ome.service.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.ome.controller.admin.order.vo.OmeOrderPageReqVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.order.OmeOrderDO;

import java.util.List;

public interface OmeOrderService {

    PageResult<OmeOrderDO> getOrderPage(OmeOrderPageReqVO reqVO);

    List<OmeOrderDO> getOrderList(Long userId);

    OmeOrderDO getOrder(Long userId, Long id);

    void updateStatus(Long userId, Long id, String status);

}

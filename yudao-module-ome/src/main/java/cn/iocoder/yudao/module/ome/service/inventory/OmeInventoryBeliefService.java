package cn.iocoder.yudao.module.ome.service.inventory;

import cn.iocoder.yudao.module.ome.controller.app.inventory.vo.AppOmeInventoryItemSaveReqVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.inventory.OmeInventoryBeliefDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.observation.OmeObservationDO;

import java.util.List;

public interface OmeInventoryBeliefService {

    List<OmeInventoryBeliefDO> getInventory(Long userId, Long homeId, String filter);

    Long createManualItem(Long userId, AppOmeInventoryItemSaveReqVO reqVO);

    OmeInventoryBeliefDO applyObservation(OmeObservationDO observation);

    void confirmBelief(Long beliefId, boolean accepted);

    OmeInventoryBeliefDO validateBeliefAccess(Long userId, Long beliefId);
}

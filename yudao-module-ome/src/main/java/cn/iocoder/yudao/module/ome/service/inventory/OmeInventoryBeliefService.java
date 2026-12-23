package cn.iocoder.yudao.module.ome.service.inventory;

import cn.iocoder.yudao.module.ome.controller.app.inventory.vo.AppOmeInventoryConfirmReqVO;
import cn.iocoder.yudao.module.ome.controller.app.inventory.vo.AppOmeInventoryItemSaveReqVO;
import cn.iocoder.yudao.module.ome.controller.app.inventory.vo.AppOmeInventoryItemUpdateReqVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.inventory.OmeInventoryBeliefDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.observation.OmeObservationDO;

import java.util.List;

public interface OmeInventoryBeliefService {

    List<OmeInventoryBeliefDO> getInventory(Long userId, Long homeId, String filter);

    Long createManualItem(Long userId, AppOmeInventoryItemSaveReqVO reqVO);

    void updateItem(Long userId, AppOmeInventoryItemUpdateReqVO reqVO);

    void confirmItem(Long userId, AppOmeInventoryConfirmReqVO reqVO);

    void removeItem(Long userId, Long id);

    OmeInventoryBeliefDO applyObservation(OmeObservationDO observation);

    void confirmBelief(Long beliefId, boolean accepted);

    void confirmBelief(Long beliefId, boolean accepted, String name);

    OmeInventoryBeliefDO validateBeliefAccess(Long userId, Long beliefId);
}

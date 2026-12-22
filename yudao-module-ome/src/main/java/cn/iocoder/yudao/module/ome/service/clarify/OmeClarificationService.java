package cn.iocoder.yudao.module.ome.service.clarify;

import cn.iocoder.yudao.module.ome.controller.app.clarify.vo.AppOmeClarificationAnswerReqVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.clarify.OmeClarificationDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.inventory.OmeInventoryBeliefDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.observation.OmeObservationDO;

import java.util.List;

public interface OmeClarificationService {

    List<OmeClarificationDO> getPendingList(Long userId, Long homeId);

    void maybeCreateFromObservation(OmeObservationDO observation, OmeInventoryBeliefDO belief);

    void answer(Long userId, Long id, AppOmeClarificationAnswerReqVO reqVO);
}

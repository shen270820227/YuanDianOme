package cn.iocoder.yudao.module.ome.service.session;

import cn.iocoder.yudao.module.ome.controller.app.device.vo.AppOmeDeviceEventReqVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.session.OmeFridgeSessionDO;

public interface OmeFridgeSessionService {

    OmeFridgeSessionDO ingestDeviceEvent(AppOmeDeviceEventReqVO reqVO);

    OmeFridgeSessionDO getSession(Long userId, Long id);

    OmeFridgeSessionDO getSessionByNo(String sessionNo);

    void confirmSession(Long userId, Long id);
}

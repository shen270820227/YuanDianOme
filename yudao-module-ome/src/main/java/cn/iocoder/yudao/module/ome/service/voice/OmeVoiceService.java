package cn.iocoder.yudao.module.ome.service.voice;

import cn.iocoder.yudao.module.ome.controller.app.voice.vo.AppOmeVoiceTextReqVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.voice.OmeVoiceInteractionDO;

public interface OmeVoiceService {

    OmeVoiceInteractionDO handleText(Long userId, AppOmeVoiceTextReqVO reqVO);
}

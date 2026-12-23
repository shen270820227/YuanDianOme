package cn.iocoder.yudao.module.ome.service.message;

import cn.iocoder.yudao.module.ome.dal.dataobject.message.OmeMessageDO;

import java.util.List;

public interface OmeMessageService {

    List<OmeMessageDO> getMessageList(Long userId);

    void markRead(Long userId, Long id);

    void markAllRead(Long userId);

}

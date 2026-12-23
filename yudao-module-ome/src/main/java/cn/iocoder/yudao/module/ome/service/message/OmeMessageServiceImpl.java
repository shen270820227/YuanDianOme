package cn.iocoder.yudao.module.ome.service.message;

import cn.iocoder.yudao.module.ome.dal.dataobject.message.OmeMessageDO;
import cn.iocoder.yudao.module.ome.dal.mysql.message.OmeMessageMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Service
@Validated
public class OmeMessageServiceImpl implements OmeMessageService {

    @Resource
    private OmeMessageMapper messageMapper;

    @Override
    public List<OmeMessageDO> getMessageList(Long userId) {
        return messageMapper.selectListByUserId(userId);
    }

    @Override
    public void markRead(Long userId, Long id) {
        OmeMessageDO message = messageMapper.selectById(id);
        if (message == null || !userId.equals(message.getUserId())) {
            return;
        }
        OmeMessageDO update = new OmeMessageDO();
        update.setId(id);
        update.setUnread(false);
        messageMapper.updateById(update);
    }

    @Override
    public void markAllRead(Long userId) {
        List<OmeMessageDO> list = messageMapper.selectListByUserId(userId);
        for (OmeMessageDO message : list) {
            if (!Boolean.TRUE.equals(message.getUnread())) {
                continue;
            }
            OmeMessageDO update = new OmeMessageDO();
            update.setId(message.getId());
            update.setUnread(false);
            messageMapper.updateById(update);
        }
    }

}

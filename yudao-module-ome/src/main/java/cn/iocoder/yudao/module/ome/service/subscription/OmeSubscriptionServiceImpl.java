package cn.iocoder.yudao.module.ome.service.subscription;

import cn.iocoder.yudao.module.ome.dal.dataobject.subscription.OmeSubscriptionDO;
import cn.iocoder.yudao.module.ome.dal.mysql.subscription.OmeSubscriptionMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class OmeSubscriptionServiceImpl implements OmeSubscriptionService {

    @Resource
    private OmeSubscriptionMapper subscriptionMapper;

    @Override
    public OmeSubscriptionDO getCurrentSubscription(Long userId) {
        return subscriptionMapper.selectLatestByUserId(userId);
    }

}

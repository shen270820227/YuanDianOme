package cn.iocoder.yudao.module.ome.service.subscription;

import cn.iocoder.yudao.module.ome.dal.dataobject.subscription.OmeSubscriptionDO;

public interface OmeSubscriptionService {

    OmeSubscriptionDO getCurrentSubscription(Long userId);

}

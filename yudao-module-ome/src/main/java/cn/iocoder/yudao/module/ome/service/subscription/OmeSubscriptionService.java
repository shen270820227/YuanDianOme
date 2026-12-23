package cn.iocoder.yudao.module.ome.service.subscription;

import cn.iocoder.yudao.module.ome.dal.dataobject.subscription.OmeSubscriptionDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.subscription.OmeSubscriptionItemDO;

import java.util.List;

public interface OmeSubscriptionService {

    /**
     * 当前账号可使用的订阅：按设备归属，账号通过所属家庭成员关系或设备绑定关系关联到设备即可使用。
     */
    OmeSubscriptionDO getCurrentSubscription(Long userId);

    /**
     * 当前账号在所有可访问设备上的订阅列表。
     */
    List<OmeSubscriptionDO> getAccessibleSubscriptions(Long userId);

    /**
     * 查询订阅项目明细；未落明细的存量订阅按方案目录兜底返回。
     */
    List<OmeSubscriptionItemDO> getSubscriptionItems(Long subscriptionId);

    /**
     * 查询订阅项目明细（含未落明细时的方案兜底）。
     */
    List<OmeSubscriptionItemDO> getSubscriptionItems(OmeSubscriptionDO subscription);

    /**
     * 查询某台设备对当前账号生效的订阅项目：只要账号添加了该设备（同一家庭/成员关系），即可使用。
     */
    List<OmeSubscriptionItemDO> getDeviceSubscriptionItems(Long userId, Long deviceId);

    /**
     * 判断当前账号在指定设备上是否拥有某个订阅项目。
     */
    boolean hasDeviceFeature(Long userId, Long deviceId, String featureCode);

}

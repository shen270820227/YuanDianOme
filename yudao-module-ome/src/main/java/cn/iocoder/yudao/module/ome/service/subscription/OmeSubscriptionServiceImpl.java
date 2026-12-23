package cn.iocoder.yudao.module.ome.service.subscription;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeDeviceDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.home.OmeHomeMemberDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.subscription.OmeSubscriptionDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.subscription.OmeSubscriptionItemDO;
import cn.iocoder.yudao.module.ome.dal.mysql.device.OmeDeviceMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.home.OmeHomeMemberMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.subscription.OmeSubscriptionItemMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.subscription.OmeSubscriptionMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
@Validated
public class OmeSubscriptionServiceImpl implements OmeSubscriptionService {

    @Resource
    private OmeSubscriptionMapper subscriptionMapper;
    @Resource
    private OmeSubscriptionItemMapper subscriptionItemMapper;
    @Resource
    private OmeDeviceMapper deviceMapper;
    @Resource
    private OmeHomeMemberMapper homeMemberMapper;

    @Override
    public OmeSubscriptionDO getCurrentSubscription(Long userId) {
        List<OmeSubscriptionDO> subscriptions = getAccessibleSubscriptions(userId);
        if (CollUtil.isNotEmpty(subscriptions)) {
            return subscriptions.stream()
                    .filter(this::isEffective)
                    .findFirst()
                    .orElse(subscriptions.get(0));
        }
        return subscriptionMapper.selectLatestByUserId(userId);
    }

    @Override
    public List<OmeSubscriptionDO> getAccessibleSubscriptions(Long userId) {
        if (userId == null) {
            return Collections.emptyList();
        }
        List<OmeSubscriptionDO> result = new ArrayList<>();
        Set<Long> seenIds = new LinkedHashSet<>();
        // 1. 设备维度：账号添加/可见设备（所属家庭或成员关系）上的订阅，所有关联账号都能使用
        List<OmeSubscriptionDO> deviceSubscriptions = subscriptionMapper.selectListByDeviceIds(accessibleDeviceIds(userId));
        for (OmeSubscriptionDO sub : deviceSubscriptions) {
            if (seenIds.add(sub.getId())) {
                result.add(sub);
            }
        }
        // 2. 兼容尚未回填 device_id 的历史订阅：按开启者账号兜底
        for (OmeSubscriptionDO sub : subscriptionMapper.selectListByUserId(userId)) {
            if (sub.getDeviceId() == null && seenIds.add(sub.getId())) {
                result.add(sub);
            }
        }
        result.sort(Comparator.comparing(OmeSubscriptionDO::getId, Comparator.nullsLast(Comparator.reverseOrder())));
        return result;
    }

    @Override
    public List<OmeSubscriptionItemDO> getSubscriptionItems(Long subscriptionId) {
        if (subscriptionId == null) {
            return Collections.emptyList();
        }
        return getSubscriptionItems(subscriptionMapper.selectById(subscriptionId));
    }

    @Override
    public List<OmeSubscriptionItemDO> getSubscriptionItems(OmeSubscriptionDO subscription) {
        if (subscription == null) {
            return Collections.emptyList();
        }
        List<OmeSubscriptionItemDO> items = subscriptionItemMapper.selectListBySubscriptionId(subscription.getId());
        if (CollUtil.isNotEmpty(items)) {
            return items;
        }
        // 存量订阅未落明细时按方案目录兜底
        return SubscriptionPlanCatalog.defaultItems(subscription.getPlanCode(), subscription.getId());
    }

    @Override
    public List<OmeSubscriptionItemDO> getDeviceSubscriptionItems(Long userId, Long deviceId) {
        if (userId == null || deviceId == null) {
            return Collections.emptyList();
        }
        if (!accessibleDeviceIds(userId).contains(deviceId)) {
            return Collections.emptyList();
        }
        List<OmeSubscriptionDO> subscriptions = subscriptionMapper.selectListByDeviceIds(Collections.singletonList(deviceId));
        if (CollUtil.isEmpty(subscriptions)) {
            return Collections.emptyList();
        }
        OmeSubscriptionDO effective = subscriptions.stream()
                .filter(this::isEffective)
                .findFirst()
                .orElse(null);
        if (effective == null) {
            return Collections.emptyList();
        }
        return getSubscriptionItems(effective).stream()
                .filter(item -> !Boolean.FALSE.equals(item.getEnabled()))
                .toList();
    }

    @Override
    public boolean hasDeviceFeature(Long userId, Long deviceId, String featureCode) {
        if (featureCode == null) {
            return false;
        }
        return getDeviceSubscriptionItems(userId, deviceId).stream()
                .anyMatch(item -> featureCode.equals(item.getFeatureCode()));
    }

    /**
     * 账号可访问的设备：其作为户主/成员的家庭下已绑定设备，以及直接绑定到该账号的设备。
     */
    private Set<Long> accessibleDeviceIds(Long userId) {
        Set<Long> deviceIds = new LinkedHashSet<>();
        List<Long> homeIds = homeMemberMapper.selectListByUserId(userId).stream()
                .map(OmeHomeMemberDO::getHomeId)
                .filter(Objects::nonNull)
                .toList();
        if (CollUtil.isNotEmpty(homeIds)) {
            List<OmeDeviceDO> homeDevices = deviceMapper.selectList(new LambdaQueryWrapperX<OmeDeviceDO>()
                    .in(OmeDeviceDO::getHomeId, homeIds)
                    .eq(OmeDeviceDO::getStatus, "bound"));
            for (OmeDeviceDO device : homeDevices) {
                deviceIds.add(device.getId());
            }
        }
        List<OmeDeviceDO> ownDevices = deviceMapper.selectList(new LambdaQueryWrapperX<OmeDeviceDO>()
                .eq(OmeDeviceDO::getUserId, userId)
                .eq(OmeDeviceDO::getStatus, "bound"));
        for (OmeDeviceDO device : ownDevices) {
            deviceIds.add(device.getId());
        }
        return deviceIds;
    }

    /**
     * 订阅是否仍在有效期内：未取消、未过期且到期时间晚于当前时间（无到期时间视为长期有效）。
     */
    private boolean isEffective(OmeSubscriptionDO subscription) {
        if (subscription == null) {
            return false;
        }
        String status = subscription.getStatus();
        if ("cancelled".equalsIgnoreCase(status) || "expired".equalsIgnoreCase(status)) {
            return false;
        }
        return subscription.getEndTime() == null || subscription.getEndTime().isAfter(LocalDateTime.now());
    }

}

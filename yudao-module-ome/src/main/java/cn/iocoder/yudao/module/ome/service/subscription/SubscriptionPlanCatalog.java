package cn.iocoder.yudao.module.ome.service.subscription;

import cn.iocoder.yudao.module.ome.dal.dataobject.subscription.OmeSubscriptionItemDO;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 订阅方案目录：定义各方案的默认订阅项目。
 * 用于新开通订阅时初始化项目明细，以及存量订阅缺少明细时的兜底展示。
 */
public final class SubscriptionPlanCatalog {

    /** 完整云端服务项目（首年含云 / 云服务年订共用） */
    private static final Map<String, String> ALL_FEATURES = new LinkedHashMap<>();

    static {
        ALL_FEATURES.put("cloud_recog", "云端识别");
        ALL_FEATURES.put("voice_asr", "语音开放句");
        ALL_FEATURES.put("recipe_gen", "菜谱生成");
        ALL_FEATURES.put("care", "亲情守护");
        ALL_FEATURES.put("alert", "异常告警");
        ALL_FEATURES.put("expiry", "临期提醒");
        ALL_FEATURES.put("report", "周报月报");
    }

    private SubscriptionPlanCatalog() {
    }

    /**
     * 返回方案默认订阅项目（未落库的临时对象，subscriptionId 可选）。
     */
    public static List<OmeSubscriptionItemDO> defaultItems(String planCode, Long subscriptionId) {
        List<OmeSubscriptionItemDO> items = new ArrayList<>();
        for (Map.Entry<String, String> entry : ALL_FEATURES.entrySet()) {
            items.add(OmeSubscriptionItemDO.builder()
                    .subscriptionId(subscriptionId)
                    .featureCode(entry.getKey())
                    .featureName(entry.getValue())
                    .enabled(true)
                    .build());
        }
        return items;
    }

    public static String featureName(String featureCode) {
        return ALL_FEATURES.getOrDefault(featureCode, featureCode);
    }

    public static Map<String, String> allFeatures() {
        return Collections.unmodifiableMap(ALL_FEATURES);
    }

}

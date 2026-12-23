package cn.iocoder.yudao.module.ome.service.admin;

import cn.iocoder.yudao.module.ome.dal.dataobject.ops.OmeOpsSettingDO;

/**
 * 运营系统设置 Service。
 *
 * <p>系统设置不仅用于运营后台展示，还被告警、语音、媒体管道、亲情守护等业务流程读取并据此调整行为。</p>
 */
public interface OmeOpsSettingService {

    /**
     * 获得当前系统设置，不存在时按默认值初始化
     */
    OmeOpsSettingDO getSetting();

    /**
     * 读取指定开关的当前值
     */
    boolean getSettingValue(String key);

    /**
     * 更新指定开关
     */
    void updateSetting(String key, boolean enabled);

    boolean isDoorAlertEnabled();

    boolean isPowerAlertEnabled();

    boolean isLensAlertEnabled();

    boolean isNightQuietEnabled();

    boolean isClipDeleteEnabled();

    boolean isCareSignalOnlyEnabled();

    /**
     * 当前是否处于夜间静音时段（22:00 - 次日 07:00）
     */
    boolean isNightQuietActive();
}

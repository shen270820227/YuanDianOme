package cn.iocoder.yudao.module.ome.service.admin;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.module.ome.dal.dataobject.ops.OmeOpsSettingDO;
import cn.iocoder.yudao.module.ome.dal.mysql.ops.OmeOpsSettingMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OmeOpsSettingServiceImpl implements OmeOpsSettingService {

    @Resource
    private OmeOpsSettingMapper opsSettingMapper;

    @Override
    public synchronized OmeOpsSettingDO getSetting() {
        List<OmeOpsSettingDO> list = opsSettingMapper.selectList();
        if (CollUtil.isNotEmpty(list)) {
            return list.get(0);
        }
        OmeOpsSettingDO setting = OmeOpsSettingDO.builder()
                .doorAlert(true).powerAlert(true).lensAlert(true)
                .nightQuiet(true).clipDelete(true).careSignalOnly(true)
                .build();
        opsSettingMapper.insert(setting);
        return setting;
    }

    @Override
    public boolean getSettingValue(String key) {
        OmeOpsSettingDO setting = getSetting();
        return switch (key) {
            case "doorAlert" -> Boolean.TRUE.equals(setting.getDoorAlert());
            case "powerAlert" -> Boolean.TRUE.equals(setting.getPowerAlert());
            case "lensAlert" -> Boolean.TRUE.equals(setting.getLensAlert());
            case "nightQuiet" -> Boolean.TRUE.equals(setting.getNightQuiet());
            case "clipDelete" -> Boolean.TRUE.equals(setting.getClipDelete());
            case "careSignalOnly" -> Boolean.TRUE.equals(setting.getCareSignalOnly());
            default -> throw new IllegalArgumentException("未知设置项");
        };
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSetting(String key, boolean enabled) {
        OmeOpsSettingDO setting = getSetting();
        OmeOpsSettingDO update = new OmeOpsSettingDO();
        update.setId(setting.getId());
        switch (key) {
            case "doorAlert" -> update.setDoorAlert(enabled);
            case "powerAlert" -> update.setPowerAlert(enabled);
            case "lensAlert" -> update.setLensAlert(enabled);
            case "nightQuiet" -> update.setNightQuiet(enabled);
            case "clipDelete" -> update.setClipDelete(enabled);
            case "careSignalOnly" -> update.setCareSignalOnly(enabled);
            default -> throw new IllegalArgumentException("未知设置项");
        }
        opsSettingMapper.updateById(update);
    }

    @Override
    public boolean isDoorAlertEnabled() {
        return Boolean.TRUE.equals(getSetting().getDoorAlert());
    }

    @Override
    public boolean isPowerAlertEnabled() {
        return Boolean.TRUE.equals(getSetting().getPowerAlert());
    }

    @Override
    public boolean isLensAlertEnabled() {
        return Boolean.TRUE.equals(getSetting().getLensAlert());
    }

    @Override
    public boolean isNightQuietEnabled() {
        return Boolean.TRUE.equals(getSetting().getNightQuiet());
    }

    @Override
    public boolean isClipDeleteEnabled() {
        return Boolean.TRUE.equals(getSetting().getClipDelete());
    }

    @Override
    public boolean isCareSignalOnlyEnabled() {
        return Boolean.TRUE.equals(getSetting().getCareSignalOnly());
    }

    @Override
    public boolean isNightQuietActive() {
        if (!isNightQuietEnabled()) {
            return false;
        }
        int hour = LocalDateTime.now().getHour();
        return hour >= 22 || hour < 7;
    }
}

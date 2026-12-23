package cn.iocoder.yudao.module.ome.service.ops;

import cn.iocoder.yudao.module.ome.dal.dataobject.ops.OmeCloudQuotaDO;
import cn.iocoder.yudao.module.ome.dal.mysql.ops.OmeCloudQuotaMapper;
import cn.iocoder.yudao.module.ome.framework.config.OmeProperties;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.YearMonth;

@Service
public class OmeQuotaServiceImpl implements OmeQuotaService {

    @Resource
    private OmeCloudQuotaMapper quotaMapper;
    @Resource
    private OmeProperties omeProperties;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public synchronized OmeCloudQuotaDO getOrCreateCurrentQuota(Long homeId) {
        String period = YearMonth.now().toString();
        OmeCloudQuotaDO quota = quotaMapper.selectByHomeIdAndPeriod(homeId, period);
        if (quota != null) {
            return quota;
        }
        OmeProperties.Quota defaults = omeProperties.getQuota();
        OmeCloudQuotaDO created = OmeCloudQuotaDO.builder()
                .homeId(homeId)
                .period(period)
                .recogUsed(0)
                .recogLimit(defaults.getRecogLimit())
                .asrUsed(0)
                .asrLimit(defaults.getAsrLimit())
                .recipeUsed(0)
                .recipeLimit(defaults.getRecipeLimit())
                .cost(BigDecimal.ZERO)
                .degrade(false)
                .build();
        quotaMapper.insert(created);
        return created;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public synchronized boolean consume(Long homeId, String resource) {
        OmeCloudQuotaDO quota = getOrCreateCurrentQuota(homeId);
        if (Boolean.TRUE.equals(quota.getDegrade())) {
            return false;
        }
        int used;
        int limit;
        switch (resource) {
            case "recog" -> {
                used = quota.getRecogUsed() == null ? 0 : quota.getRecogUsed();
                limit = quota.getRecogLimit() == null ? omeProperties.getQuota().getRecogLimit() : quota.getRecogLimit();
            }
            case "asr" -> {
                used = quota.getAsrUsed() == null ? 0 : quota.getAsrUsed();
                limit = quota.getAsrLimit() == null ? omeProperties.getQuota().getAsrLimit() : quota.getAsrLimit();
            }
            case "recipe" -> {
                used = quota.getRecipeUsed() == null ? 0 : quota.getRecipeUsed();
                limit = quota.getRecipeLimit() == null ? omeProperties.getQuota().getRecipeLimit() : quota.getRecipeLimit();
            }
            default -> throw new IllegalArgumentException("未知配额类型：" + resource);
        }
        if (used >= limit) {
            OmeCloudQuotaDO update = new OmeCloudQuotaDO();
            update.setId(quota.getId());
            update.setDegrade(true);
            quotaMapper.updateById(update);
            return false;
        }
        OmeCloudQuotaDO update = new OmeCloudQuotaDO();
        update.setId(quota.getId());
        switch (resource) {
            case "recog" -> update.setRecogUsed(used + 1);
            case "asr" -> update.setAsrUsed(used + 1);
            case "recipe" -> update.setRecipeUsed(used + 1);
            default -> { }
        }
        quotaMapper.updateById(update);
        return true;
    }

    @Override
    public boolean isDegraded(Long homeId) {
        OmeCloudQuotaDO quota = getOrCreateCurrentQuota(homeId);
        return Boolean.TRUE.equals(quota.getDegrade());
    }
}

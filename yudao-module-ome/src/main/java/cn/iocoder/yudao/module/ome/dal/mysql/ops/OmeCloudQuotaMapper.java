package cn.iocoder.yudao.module.ome.dal.mysql.ops;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.ome.dal.dataobject.ops.OmeCloudQuotaDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.YearMonth;
import java.util.Collection;
import java.util.List;

@Mapper
public interface OmeCloudQuotaMapper extends BaseMapperX<OmeCloudQuotaDO> {

    /** 当前自然月（yyyy-MM） */
    static String currentPeriod() {
        return YearMonth.now().toString();
    }

    default List<OmeCloudQuotaDO> selectListByHomeIdsAndPeriod(Collection<Long> homeIds, String period) {
        return selectList(new LambdaQueryWrapperX<OmeCloudQuotaDO>()
                .inIfPresent(OmeCloudQuotaDO::getHomeId, homeIds)
                .eq(OmeCloudQuotaDO::getPeriod, period));
    }

    default OmeCloudQuotaDO selectCurrentByHomeId(Long homeId) {
        return selectByHomeIdAndPeriod(homeId, currentPeriod());
    }

    default OmeCloudQuotaDO selectLatestByHomeId(Long homeId) {
        return selectOne(new LambdaQueryWrapperX<OmeCloudQuotaDO>()
                .eq(OmeCloudQuotaDO::getHomeId, homeId)
                .orderByDesc(OmeCloudQuotaDO::getPeriod)
                .last("LIMIT 1"));
    }

    default OmeCloudQuotaDO selectByHomeIdAndPeriod(Long homeId, String period) {
        return selectOne(new LambdaQueryWrapperX<OmeCloudQuotaDO>()
                .eq(OmeCloudQuotaDO::getHomeId, homeId)
                .eq(OmeCloudQuotaDO::getPeriod, period));
    }
}

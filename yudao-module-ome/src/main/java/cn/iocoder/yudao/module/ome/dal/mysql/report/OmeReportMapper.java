package cn.iocoder.yudao.module.ome.dal.mysql.report;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.ome.dal.dataobject.report.OmeReportDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OmeReportMapper extends BaseMapperX<OmeReportDO> {

    default OmeReportDO selectLatest(Long homeId, String type) {
        return selectOne(new LambdaQueryWrapperX<OmeReportDO>()
                .eq(OmeReportDO::getHomeId, homeId)
                .eq(OmeReportDO::getType, type)
                .orderByDesc(OmeReportDO::getId)
                .last("LIMIT 1"));
    }
}

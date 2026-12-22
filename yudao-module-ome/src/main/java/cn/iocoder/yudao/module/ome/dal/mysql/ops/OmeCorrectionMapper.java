package cn.iocoder.yudao.module.ome.dal.mysql.ops;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.ome.dal.dataobject.ops.OmeCorrectionDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OmeCorrectionMapper extends BaseMapperX<OmeCorrectionDO> {

    default OmeCorrectionDO selectByCorrectionNo(String correctionNo) {
        return selectOne(OmeCorrectionDO::getCorrectionNo, correctionNo);
    }
}

package cn.iocoder.yudao.module.ome.dal.mysql.ops;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.ome.dal.dataobject.ops.OmeFirmwareDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OmeFirmwareMapper extends BaseMapperX<OmeFirmwareDO> {

    default OmeFirmwareDO selectByVersion(String version) {
        return selectOne(OmeFirmwareDO::getVersion, version);
    }
}

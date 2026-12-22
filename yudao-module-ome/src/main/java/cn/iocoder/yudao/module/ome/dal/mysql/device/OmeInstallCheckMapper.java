package cn.iocoder.yudao.module.ome.dal.mysql.device;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeInstallCheckDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OmeInstallCheckMapper extends BaseMapperX<OmeInstallCheckDO> {

    default OmeInstallCheckDO selectLatestByDeviceId(Long deviceId) {
        return selectOne(new LambdaQueryWrapperX<OmeInstallCheckDO>()
                .eq(OmeInstallCheckDO::getDeviceId, deviceId)
                .orderByDesc(OmeInstallCheckDO::getId)
                .last("LIMIT 1"));
    }
}

package cn.iocoder.yudao.module.ome.dal.mysql.device;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeDeviceShadowDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OmeDeviceShadowMapper extends BaseMapperX<OmeDeviceShadowDO> {

    default OmeDeviceShadowDO selectByDeviceId(Long deviceId) {
        return selectOne(OmeDeviceShadowDO::getDeviceId, deviceId);
    }
}

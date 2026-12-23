package cn.iocoder.yudao.module.ome.dal.mysql.device;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeDeviceSettingDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OmeDeviceSettingMapper extends BaseMapperX<OmeDeviceSettingDO> {

    default OmeDeviceSettingDO selectByDeviceId(Long deviceId) {
        return selectOne(OmeDeviceSettingDO::getDeviceId, deviceId);
    }
}

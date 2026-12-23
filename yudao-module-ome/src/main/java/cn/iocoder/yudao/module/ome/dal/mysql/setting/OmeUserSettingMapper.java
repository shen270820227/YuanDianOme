package cn.iocoder.yudao.module.ome.dal.mysql.setting;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.ome.dal.dataobject.setting.OmeUserSettingDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OmeUserSettingMapper extends BaseMapperX<OmeUserSettingDO> {

    default OmeUserSettingDO selectByUserId(Long userId) {
        return selectOne(new LambdaQueryWrapperX<OmeUserSettingDO>()
                .eqIfPresent(OmeUserSettingDO::getUserId, userId));
    }

}

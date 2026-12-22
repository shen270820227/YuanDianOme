package cn.iocoder.yudao.module.ome.dal.mysql.fridge;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.ome.dal.dataobject.fridge.OmeFridgeModelDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OmeFridgeModelMapper extends BaseMapperX<OmeFridgeModelDO> {

    default OmeFridgeModelDO selectBySkuCode(String skuCode) {
        return selectOne(OmeFridgeModelDO::getSkuCode, skuCode);
    }

}

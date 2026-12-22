package cn.iocoder.yudao.module.ome.dal.mysql.ops;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.ome.dal.dataobject.ops.OmePipelineDlqDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OmePipelineDlqMapper extends BaseMapperX<OmePipelineDlqDO> {

    default OmePipelineDlqDO selectByDlqNo(String dlqNo) {
        return selectOne(OmePipelineDlqDO::getDlqNo, dlqNo);
    }
}

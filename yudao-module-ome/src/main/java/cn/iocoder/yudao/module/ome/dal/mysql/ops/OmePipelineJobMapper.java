package cn.iocoder.yudao.module.ome.dal.mysql.ops;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.ome.dal.dataobject.ops.OmePipelineJobDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OmePipelineJobMapper extends BaseMapperX<OmePipelineJobDO> {

    default OmePipelineJobDO selectByJobNo(String jobNo) {
        return selectOne(OmePipelineJobDO::getJobNo, jobNo);
    }
}

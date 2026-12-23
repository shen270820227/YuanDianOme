package cn.iocoder.yudao.module.ome.dal.mysql.clarify;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.ome.dal.dataobject.clarify.OmeClarificationDO;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Mapper
public interface OmeClarificationMapper extends BaseMapperX<OmeClarificationDO> {

    default List<OmeClarificationDO> selectPendingBySessionIds(Collection<Long> sessionIds) {
        if (sessionIds == null || sessionIds.isEmpty()) {
            return Collections.emptyList();
        }
        return selectList(new LambdaQueryWrapperX<OmeClarificationDO>()
                .in(OmeClarificationDO::getSessionId, sessionIds)
                .eq(OmeClarificationDO::getStatus, "pending")
                .orderByDesc(OmeClarificationDO::getId));
    }

    default Long selectPendingCountBySessionId(Long sessionId) {
        return selectCount(new LambdaQueryWrapperX<OmeClarificationDO>()
                .eq(OmeClarificationDO::getSessionId, sessionId)
                .eq(OmeClarificationDO::getStatus, "pending"));
    }

    /**
     * 食材被用户直接确认/修改/移除后，关闭该信念下仍在等待回答的澄清任务。
     */
    default void resolvePendingByBeliefId(Long beliefId, String status) {
        if (beliefId == null) {
            return;
        }
        update(null, new LambdaUpdateWrapper<OmeClarificationDO>()
                .eq(OmeClarificationDO::getBeliefId, beliefId)
                .eq(OmeClarificationDO::getStatus, "pending")
                .set(OmeClarificationDO::getStatus, status)
                .set(OmeClarificationDO::getAnsweredAt, LocalDateTime.now()));
    }
}

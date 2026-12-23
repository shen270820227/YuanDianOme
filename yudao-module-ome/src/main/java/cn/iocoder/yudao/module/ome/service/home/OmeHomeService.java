package cn.iocoder.yudao.module.ome.service.home;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.ome.controller.admin.home.vo.OmeHomePageReqVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.home.OmeHomeDO;

import java.util.List;

public interface OmeHomeService {

    PageResult<OmeHomeDO> getHomePage(OmeHomePageReqVO reqVO);

    List<OmeHomeDO> getHomeListByUserId(Long userId);

    OmeHomeDO getOrCreateDefaultHome(Long userId, String homeName);

    /**
     * 按家庭名称查找当前用户的家庭，不存在时以该名称创建一个新家庭
     */
    OmeHomeDO getOrCreateHomeByName(Long userId, String homeName);

    /**
     * 新建家庭空间，名称在当前用户的家庭中不能重复
     */
    OmeHomeDO createHome(Long userId, String name);

    /**
     * 删除家庭及其成员关系（用于设备解绑后家庭内已无设备时同步清理）
     */
    void deleteHome(Long homeId);

    void validateHomeAccess(Long userId, Long homeId);

}

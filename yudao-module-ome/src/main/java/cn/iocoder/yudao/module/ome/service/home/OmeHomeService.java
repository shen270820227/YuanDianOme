package cn.iocoder.yudao.module.ome.service.home;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.ome.controller.admin.home.vo.OmeHomePageReqVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.home.OmeHomeDO;

import java.util.List;

public interface OmeHomeService {

    PageResult<OmeHomeDO> getHomePage(OmeHomePageReqVO reqVO);

    List<OmeHomeDO> getHomeListByUserId(Long userId);

    OmeHomeDO getOrCreateDefaultHome(Long userId, String homeName);

    void validateHomeAccess(Long userId, Long homeId);

}

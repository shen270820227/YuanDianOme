package cn.iocoder.yudao.module.ome.service.home;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.ome.controller.admin.home.vo.OmeHomePageReqVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.home.OmeHomeDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.home.OmeHomeMemberDO;
import cn.iocoder.yudao.module.ome.dal.mysql.home.OmeHomeMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.home.OmeHomeMemberMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.Collections;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.module.ome.enums.ErrorCodeConstants.HOME_FORBIDDEN;
import static cn.iocoder.yudao.module.ome.enums.ErrorCodeConstants.HOME_NOT_EXISTS;

@Service
@Validated
public class OmeHomeServiceImpl implements OmeHomeService {

    @Resource
    private OmeHomeMapper homeMapper;
    @Resource
    private OmeHomeMemberMapper homeMemberMapper;

    @Override
    public PageResult<OmeHomeDO> getHomePage(OmeHomePageReqVO reqVO) {
        return homeMapper.selectPage(reqVO);
    }

    @Override
    public List<OmeHomeDO> getHomeListByUserId(Long userId) {
        List<OmeHomeMemberDO> members = homeMemberMapper.selectListByUserId(userId);
        if (CollUtil.isEmpty(members)) {
            return Collections.singletonList(getOrCreateDefaultHome(userId, "我家"));
        }
        return homeMapper.selectByIds(convertList(members, OmeHomeMemberDO::getHomeId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OmeHomeDO getOrCreateDefaultHome(Long userId, String homeName) {
        String name = StrUtil.blankToDefault(homeName, "我家");
        List<OmeHomeMemberDO> members = homeMemberMapper.selectListByUserId(userId);
        if (CollUtil.isNotEmpty(members)) {
            List<OmeHomeDO> homes = homeMapper.selectByIds(convertList(members, OmeHomeMemberDO::getHomeId));
            if (CollUtil.isNotEmpty(homes)) {
                return homes.stream()
                        .filter(home -> name.equals(home.getName()))
                        .findFirst()
                        .orElse(homes.get(0));
            }
        }
        OmeHomeDO home = OmeHomeDO.builder()
                .name(name)
                .ownerUserId(userId)
                .build();
        homeMapper.insert(home);
        homeMemberMapper.insert(OmeHomeMemberDO.builder()
                .homeId(home.getId())
                .userId(userId)
                .role("owner")
                .build());
        return home;
    }

    @Override
    public void validateHomeAccess(Long userId, Long homeId) {
        OmeHomeDO home = homeMapper.selectById(homeId);
        if (home == null) {
            throw exception(HOME_NOT_EXISTS);
        }
        if (homeMemberMapper.selectByHomeIdAndUserId(homeId, userId) == null) {
            throw exception(HOME_FORBIDDEN);
        }
    }

}

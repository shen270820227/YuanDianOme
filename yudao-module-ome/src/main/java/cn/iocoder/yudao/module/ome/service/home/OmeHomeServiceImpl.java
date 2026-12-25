package cn.iocoder.yudao.module.ome.service.home;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.ome.controller.admin.home.vo.OmeHomePageReqVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.home.OmeHomeDO;
import cn.iocoder.yudao.module.ome.dal.dataobject.home.OmeHomeMemberDO;
import cn.iocoder.yudao.module.ome.dal.mysql.device.OmeDeviceMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.home.OmeHomeMapper;
import cn.iocoder.yudao.module.ome.dal.mysql.home.OmeHomeMemberMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.module.ome.enums.ErrorCodeConstants.HOME_FORBIDDEN;
import static cn.iocoder.yudao.module.ome.enums.ErrorCodeConstants.HOME_NAME_EXISTS;
import static cn.iocoder.yudao.module.ome.enums.ErrorCodeConstants.HOME_NOT_EXISTS;

@Service
@Validated
public class OmeHomeServiceImpl implements OmeHomeService {

    @Resource
    private OmeHomeMapper homeMapper;
    @Resource
    private OmeHomeMemberMapper homeMemberMapper;
    @Resource
    private OmeDeviceMapper deviceMapper;

    @Override
    public PageResult<OmeHomeDO> getHomePage(OmeHomePageReqVO reqVO) {
        return homeMapper.selectPage(reqVO);
    }

    @Override
    public synchronized List<OmeHomeDO> getHomeListByUserId(Long userId) {
        List<OmeHomeMemberDO> members = homeMemberMapper.selectListByUserId(userId);
        if (CollUtil.isEmpty(members)) {
            // 没有设备时不再自动创建默认“我家”家庭，仅在添加设备时按家庭名称创建
            return Collections.emptyList();
        }
        List<OmeHomeDO> homes = homeMapper.selectByIds(convertList(members, OmeHomeMemberDO::getHomeId));
        // 兼容历史自动创建的默认“我家”：没有绑定设备的家庭不返回给客户端
        return homes.stream()
                .filter(Objects::nonNull)
                .filter(home -> CollUtil.isNotEmpty(
                        deviceMapper.selectListByHomeIds(Collections.singletonList(home.getId()))))
                .toList();
    }

    @Override
    public synchronized OmeHomeDO getOrCreateDefaultHome(Long userId, String homeName) {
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
        // 加锁后再次检查，避免登录后客户端并发刷新时重复创建默认家庭
        return createDefaultHomeIfAbsent(userId, name);
    }

    @Override
    public synchronized OmeHomeDO getOrCreateHomeByName(Long userId, String homeName) {
        String name = StrUtil.blankToDefault(homeName, "我家");
        List<OmeHomeMemberDO> members = homeMemberMapper.selectListByUserId(userId);
        if (CollUtil.isNotEmpty(members)) {
            List<OmeHomeDO> homes = homeMapper.selectByIds(convertList(members, OmeHomeMemberDO::getHomeId));
            for (OmeHomeDO home : homes) {
                if (name.equals(home.getName())) {
                    return home;
                }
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
                .status("active")
                .build());
        return home;
    }

    @Override
    public synchronized OmeHomeDO createHome(Long userId, String name) {
        String homeName = StrUtil.trimToEmpty(name);
        if (StrUtil.isBlank(homeName)) {
            throw new IllegalArgumentException("家庭名称不能为空");
        }
        List<OmeHomeMemberDO> members = homeMemberMapper.selectListByUserId(userId);
        if (CollUtil.isNotEmpty(members)) {
            List<OmeHomeDO> homes = homeMapper.selectByIds(convertList(members, OmeHomeMemberDO::getHomeId));
            boolean exists = homes.stream().anyMatch(home -> homeName.equals(home.getName()));
            if (exists) {
                throw exception(HOME_NAME_EXISTS);
            }
        }
        OmeHomeDO home = OmeHomeDO.builder()
                .name(homeName)
                .ownerUserId(userId)
                .build();
        homeMapper.insert(home);
        homeMemberMapper.insert(OmeHomeMemberDO.builder()
                .homeId(home.getId())
                .userId(userId)
                .role("owner")
                .status("active")
                .build());
        return home;
    }

    private OmeHomeDO createDefaultHomeIfAbsent(Long userId, String name) {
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
                .status("active")
                .build());
        return home;
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public void deleteHome(Long homeId) {
        if (homeId == null) {
            return;
        }
        homeMemberMapper.deleteByHomeId(homeId);
        homeMapper.deleteById(homeId);
    }

    @Override
    public void validateHomeAccess(Long userId, Long homeId) {
        if (homeId == null) {
            throw exception(HOME_NOT_EXISTS);
        }
        OmeHomeDO home = homeMapper.selectById(homeId);
        if (home == null) {
            throw exception(HOME_NOT_EXISTS);
        }
        if (homeMemberMapper.selectByHomeIdAndUserId(homeId, userId) == null) {
            throw exception(HOME_FORBIDDEN);
        }
    }

}

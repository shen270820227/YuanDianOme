package cn.iocoder.yudao.module.ome.service.admin;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.ome.controller.admin.ops.vo.OmeAdminRoleSaveReqVO;
import cn.iocoder.yudao.module.ome.controller.admin.ops.vo.OmeAdminStaffUpdateReqVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.ops.OmeOpsLogDO;
import cn.iocoder.yudao.module.ome.dal.mysql.ops.OmeOpsLogMapper;
import cn.iocoder.yudao.module.ome.enums.OmeAdminPermissions;
import cn.iocoder.yudao.module.system.controller.admin.permission.vo.role.RoleSaveReqVO;
import cn.iocoder.yudao.module.system.controller.admin.user.vo.user.UserSaveReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.permission.MenuDO;
import cn.iocoder.yudao.module.system.dal.dataobject.permission.RoleDO;
import cn.iocoder.yudao.module.system.dal.dataobject.user.AdminUserDO;
import cn.iocoder.yudao.module.system.dal.mysql.user.AdminUserMapper;
import cn.iocoder.yudao.module.system.enums.permission.RoleCodeEnum;
import cn.iocoder.yudao.module.system.enums.permission.RoleTypeEnum;
import cn.iocoder.yudao.module.system.service.permission.MenuService;
import cn.iocoder.yudao.module.system.service.permission.PermissionService;
import cn.iocoder.yudao.module.system.service.permission.RoleService;
import cn.iocoder.yudao.module.system.service.user.AdminUserService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.ome.enums.ErrorCodeConstants.*;

@Service
@Validated
public class OmeAdminRbacServiceImpl implements OmeAdminRbacService {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Resource
    private RoleService roleService;
    @Resource
    private PermissionService permissionService;
    @Resource
    private MenuService menuService;
    @Resource
    private AdminUserService adminUserService;
    @Resource
    private AdminUserMapper adminUserMapper;
    @Resource
    private OmeOpsLogMapper opsLogMapper;

    @Override
    public List<Map<String, Object>> getRoleList() {
        return roleService.getRoleList().stream()
                .filter(this::isCustomRole)
                .sorted(Comparator.comparing(RoleDO::getSort, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(RoleDO::getId))
                .map(role -> {
                    Map<String, Object> row = toRoleMap(role);
                    Set<Long> menuIds = permissionService.getRoleMenuListByRoleId(Collections.singleton(role.getId()));
                    row.put("menuIds", new ArrayList<>(menuIds));
                    return row;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> getSimpleRoleList() {
        return roleService.getRoleListByStatus(Collections.singleton(CommonStatusEnum.ENABLE.getStatus())).stream()
                .filter(this::isCustomRole)
                .filter(role -> !RoleCodeEnum.isSuperAdmin(role.getCode()))
                .sorted(Comparator.comparing(RoleDO::getSort, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(RoleDO::getId))
                .map(this::toRoleMap)
                .collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> getPermissionTree() {
        List<MenuDO> menus = menuService.getMenuList();
        List<MenuDO> allowed = filterOmeAdminMenus(menus);
        if (allowed.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, List<MenuDO>> childrenMap = allowed.stream()
                .collect(Collectors.groupingBy(MenuDO::getParentId));
        return buildMenuNodes(OmeAdminPermissions.MENU_ROOT_ID, childrenMap);
    }

    @Override
    public List<Map<String, Object>> getStaffList() {
        List<AdminUserDO> users = adminUserMapper.selectList();
        users.sort(Comparator.comparing(AdminUserDO::getId, Comparator.nullsLast(Long::compareTo)));
        List<Map<String, Object>> list = new ArrayList<>();
        for (AdminUserDO user : users) {
            Set<Long> roleIds = permissionService.getUserRoleIdListByUserId(user.getId());
            List<RoleDO> roles = roleIds.isEmpty() ? Collections.emptyList() : roleService.getRoleList(roleIds);
            roles = roles.stream()
                    .sorted(Comparator.comparing(RoleDO::getSort, Comparator.nullsLast(Integer::compareTo)))
                    .collect(Collectors.toList());
            List<Map<String, Object>> roleInfos = new ArrayList<>();
            for (RoleDO role : roles) {
                Map<String, Object> info = new LinkedHashMap<>();
                info.put("id", role.getId());
                info.put("name", role.getName());
                info.put("code", role.getCode());
                roleInfos.add(info);
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", user.getId());
            row.put("username", user.getUsername());
            row.put("name", StrUtil.blankToDefault(user.getNickname(), user.getUsername()));
            row.put("phone", StrUtil.blankToDefault(user.getMobile(), ""));
            row.put("email", StrUtil.blankToDefault(user.getEmail(), ""));
            row.put("remark", StrUtil.blankToDefault(user.getRemark(), ""));
            row.put("role", roles.isEmpty() ? "未分配"
                    : roles.stream().map(RoleDO::getName).collect(Collectors.joining("、")));
            row.put("roles", roleInfos);
            row.put("roleIds", new ArrayList<>(roleIds));
            row.put("status", user.getStatus());
            row.put("statusLabel", CommonStatusEnum.ENABLE.getStatus().equals(user.getStatus()) ? "启用" : "停用");
            row.put("superAdmin", hasSuperAdminRole(roles));
            row.put("createdAt", user.getCreateTime() == null ? "—" : user.getCreateTime().format(TIME_FMT));
            list.add(row);
        }
        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createRole(OmeAdminRoleSaveReqVO reqVO) {
        RoleSaveReqVO saveReqVO = new RoleSaveReqVO();
        saveReqVO.setName(reqVO.getName().trim());
        saveReqVO.setCode(reqVO.getCode().trim());
        saveReqVO.setSort(reqVO.getSort() == null ? 10 : reqVO.getSort());
        saveReqVO.setStatus(reqVO.getStatus() == null ? CommonStatusEnum.ENABLE.getStatus() : reqVO.getStatus());
        saveReqVO.setRemark(reqVO.getRemark());
        Long roleId = roleService.createRole(saveReqVO, RoleTypeEnum.CUSTOM.getType());
        permissionService.assignRoleMenu(roleId, normalizeMenuIds(reqVO.getMenuIds()));
        addLog("新增运营角色", saveReqVO.getName() + "(" + saveReqVO.getCode() + ")");
        return roleId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRole(Long id, OmeAdminRoleSaveReqVO reqVO) {
        RoleDO role = requireEditableRole(id);
        RoleSaveReqVO saveReqVO = new RoleSaveReqVO();
        saveReqVO.setId(id);
        saveReqVO.setName(reqVO.getName().trim());
        saveReqVO.setCode(reqVO.getCode().trim());
        saveReqVO.setSort(reqVO.getSort() == null ? role.getSort() : reqVO.getSort());
        saveReqVO.setStatus(reqVO.getStatus() == null ? role.getStatus() : reqVO.getStatus());
        saveReqVO.setRemark(reqVO.getRemark() == null ? role.getRemark() : reqVO.getRemark());
        roleService.updateRole(saveReqVO);
        if (reqVO.getMenuIds() != null) {
            permissionService.assignRoleMenu(id, normalizeMenuIds(reqVO.getMenuIds()));
        }
        addLog("修改运营角色", saveReqVO.getName() + "(" + saveReqVO.getCode() + ")");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(Long id) {
        RoleDO role = requireEditableRole(id);
        Set<Long> userIds = permissionService.getUserRoleIdListByRoleId(Collections.singleton(id));
        if (CollUtil.isNotEmpty(userIds)) {
            throw exception(ADMIN_ROLE_IN_USE);
        }
        roleService.deleteRole(id);
        addLog("删除运营角色", role.getName() + "(" + role.getCode() + ")");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStaff(Long id, OmeAdminStaffUpdateReqVO reqVO) {
        Long operatorId = SecurityFrameworkUtils.getLoginUserId();
        AdminUserDO user = adminUserService.getUser(id);
        if (user == null) {
            throw exception(ADMIN_STAFF_NOT_EXISTS);
        }
        if (isSuperAdmin(id)) {
            throw exception(ADMIN_STAFF_PROTECTED);
        }
        if (id.equals(operatorId) && reqVO.getStatus() != null
                && CommonStatusEnum.isDisable(reqVO.getStatus())) {
            throw exception(ADMIN_STAFF_SELF_PROTECTED);
        }
        // 校验角色只能从可分配的运营角色中选择
        if (reqVO.getRoleIds() != null) {
            Set<Long> roleIds = reqVO.getRoleIds().stream()
                    .filter(Objects::nonNull).collect(Collectors.toSet());
            Set<Long> assignableRoleIds = getSimpleRoleList().stream()
                    .map(item -> (Long) item.get("id")).collect(Collectors.toSet());
            if (!assignableRoleIds.containsAll(roleIds)) {
                throw exception(ADMIN_ROLE_NOT_ASSIGNABLE);
            }
            permissionService.assignUserRole(id, roleIds);
        }
        // 更新基础资料
        UserSaveReqVO saveReqVO = new UserSaveReqVO();
        saveReqVO.setId(user.getId());
        saveReqVO.setUsername(user.getUsername());
        saveReqVO.setNickname(StrUtil.isNotBlank(reqVO.getNickname()) ? reqVO.getNickname().trim() : user.getNickname());
        saveReqVO.setMobile(StrUtil.isNotBlank(reqVO.getMobile()) ? reqVO.getMobile().trim() : user.getMobile());
        saveReqVO.setEmail(user.getEmail());
        saveReqVO.setRemark(reqVO.getRemark() != null ? reqVO.getRemark() : user.getRemark());
        saveReqVO.setDeptId(user.getDeptId());
        saveReqVO.setPostIds(user.getPostIds());
        saveReqVO.setSex(user.getSex());
        saveReqVO.setAvatar(user.getAvatar());
        adminUserService.updateUser(saveReqVO);
        if (reqVO.getStatus() != null) {
            adminUserService.updateUserStatus(id, reqVO.getStatus());
        }
        addLog("修改运营账号", user.getUsername());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteStaff(Long id) {
        Long operatorId = SecurityFrameworkUtils.getLoginUserId();
        if (id.equals(operatorId)) {
            throw exception(ADMIN_STAFF_SELF_PROTECTED);
        }
        AdminUserDO user = adminUserService.getUser(id);
        if (user == null) {
            throw exception(ADMIN_STAFF_NOT_EXISTS);
        }
        if (isSuperAdmin(id)) {
            throw exception(ADMIN_STAFF_PROTECTED);
        }
        adminUserService.deleteUser(id);
        addLog("删除运营账号", user.getUsername());
    }

    // ========== 内部方法 ==========

    private boolean isCustomRole(RoleDO role) {
        return RoleTypeEnum.CUSTOM.getType().equals(role.getType())
                || StrUtil.startWith(role.getCode(), "ome_");
    }

    private Map<String, Object> toRoleMap(RoleDO role) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", role.getId());
        row.put("name", role.getName());
        row.put("code", role.getCode());
        row.put("sort", role.getSort());
        row.put("status", role.getStatus());
        row.put("statusLabel", CommonStatusEnum.ENABLE.getStatus().equals(role.getStatus()) ? "启用" : "停用");
        row.put("remark", StrUtil.blankToDefault(role.getRemark(), ""));
        return row;
    }

    private RoleDO requireEditableRole(Long id) {
        RoleDO role = roleService.getRole(id);
        if (role == null) {
            throw exception(ADMIN_ROLE_NOT_EXISTS);
        }
        if (!isCustomRole(role) || RoleCodeEnum.isSuperAdmin(role.getCode())) {
            throw exception(ADMIN_ROLE_PROTECTED);
        }
        return role;
    }

    private boolean isSuperAdmin(Long userId) {
        Set<Long> roleIds = permissionService.getUserRoleIdListByUserId(userId);
        if (CollUtil.isEmpty(roleIds)) {
            return false;
        }
        return hasSuperAdminRole(roleService.getRoleList(roleIds));
    }

    private boolean hasSuperAdminRole(List<RoleDO> roles) {
        if (CollUtil.isEmpty(roles)) {
            return false;
        }
        return roles.stream().anyMatch(role -> RoleCodeEnum.isSuperAdmin(role.getCode()));
    }

    private List<MenuDO> filterOmeAdminMenus(List<MenuDO> menus) {
        Map<Long, MenuDO> menuMap = menus.stream()
                .collect(Collectors.toMap(MenuDO::getId, menu -> menu, (a, b) -> a));
        if (!menuMap.containsKey(OmeAdminPermissions.MENU_ROOT_ID)) {
            return Collections.emptyList();
        }
        Set<Long> allowedIds = new HashSet<>();
        Deque<Long> queue = new ArrayDeque<>();
        queue.add(OmeAdminPermissions.MENU_ROOT_ID);
        while (!queue.isEmpty()) {
            Long id = queue.poll();
            if (!allowedIds.add(id)) {
                continue;
            }
            for (MenuDO menu : menus) {
                if (id.equals(menu.getParentId())) {
                    queue.add(menu.getId());
                }
            }
        }
        return menus.stream().filter(menu -> allowedIds.contains(menu.getId())).collect(Collectors.toList());
    }

    private List<Map<String, Object>> buildMenuNodes(Long parentId, Map<Long, List<MenuDO>> childrenMap) {
        List<MenuDO> children = childrenMap.getOrDefault(parentId, Collections.emptyList());
        children = children.stream()
                .sorted(Comparator.comparing(MenuDO::getSort, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(MenuDO::getId))
                .collect(Collectors.toList());
        List<Map<String, Object>> nodes = new ArrayList<>();
        for (MenuDO menu : children) {
            Map<String, Object> node = new LinkedHashMap<>();
            node.put("id", menu.getId());
            node.put("parentId", menu.getParentId());
            node.put("name", menu.getName());
            node.put("type", menu.getType());
            node.put("permission", StrUtil.blankToDefault(menu.getPermission(), ""));
            node.put("sort", menu.getSort());
            node.put("children", buildMenuNodes(menu.getId(), childrenMap));
            nodes.add(node);
        }
        return nodes;
    }

    private Set<Long> normalizeMenuIds(Collection<Long> menuIds) {
        List<MenuDO> menus = menuService.getMenuList();
        List<MenuDO> allowed = filterOmeAdminMenus(menus);
        Set<Long> allowedIds = allowed.stream().map(MenuDO::getId).collect(Collectors.toSet());
        Map<Long, Long> parentMap = menus.stream()
                .collect(Collectors.toMap(MenuDO::getId, MenuDO::getParentId, (a, b) -> a));
        Set<Long> result = new LinkedHashSet<>();
        Collection<Long> safeMenuIds = menuIds == null ? Collections.emptyList() : menuIds;
        for (Long menuId : safeMenuIds) {
            if (menuId == null || !allowedIds.contains(menuId)) {
                continue;
            }
            Long current = menuId;
            while (current != null && allowedIds.contains(current) && result.add(current)) {
                if (current.equals(OmeAdminPermissions.MENU_ROOT_ID)) {
                    break;
                }
                current = parentMap.get(current);
            }
        }
        return result;
    }

    private void addLog(String action, String detail) {
        String actor = StrUtil.blankToDefault(SecurityFrameworkUtils.getLoginUserNickname(), "系统管理员");
        opsLogMapper.insert(OmeOpsLogDO.builder().actor(actor).action(action).detail(detail).build());
    }

}

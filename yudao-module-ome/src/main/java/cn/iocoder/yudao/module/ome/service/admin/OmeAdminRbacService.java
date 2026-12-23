package cn.iocoder.yudao.module.ome.service.admin;

import cn.iocoder.yudao.module.ome.controller.admin.ops.vo.OmeAdminRoleSaveReqVO;
import cn.iocoder.yudao.module.ome.controller.admin.ops.vo.OmeAdminStaffUpdateReqVO;

import java.util.List;
import java.util.Map;

/**
 * 运营后台权限管理 Service：角色、角色菜单授权、运营账号角色分配
 */
public interface OmeAdminRbacService {

    /**
     * 获得运营后台可管理的角色列表（含已授权菜单编号）
     */
    List<Map<String, Object>> getRoleList();

    /**
     * 获得可分配的精简角色列表
     */
    List<Map<String, Object>> getSimpleRoleList();

    /**
     * 获得运营后台权限菜单树
     */
    List<Map<String, Object>> getPermissionTree();

    /**
     * 获得运营账号列表（含角色、状态）
     */
    List<Map<String, Object>> getStaffList();

    Long createRole(OmeAdminRoleSaveReqVO reqVO);

    void updateRole(Long id, OmeAdminRoleSaveReqVO reqVO);

    void deleteRole(Long id);

    void updateStaff(Long id, OmeAdminStaffUpdateReqVO reqVO);

    void deleteStaff(Long id);

}

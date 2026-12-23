package cn.iocoder.yudao.module.ome.controller.admin.ops;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.ome.controller.admin.ops.vo.OmeAdminRoleSaveReqVO;
import cn.iocoder.yudao.module.ome.enums.OmeAdminPermissions;
import cn.iocoder.yudao.module.ome.service.admin.OmeAdminRbacService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 运营角色权限")
@RestController
@RequestMapping("/ome/admin/roles")
@Validated
public class OmeAdminRoleController {

    @Resource
    private OmeAdminRbacService rbacService;

    @GetMapping("/list")
    @Operation(summary = "获得运营角色列表（含菜单权限）")
    @PreAuthorize("@ss.hasPermission('" + OmeAdminPermissions.ROLE_QUERY + "')")
    public CommonResult<List<Map<String, Object>>> getRoleList() {
        return success(rbacService.getRoleList());
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获得可分配的角色精简列表")
    @PreAuthorize("@ss.hasAnyPermissions('" + OmeAdminPermissions.ROLE_QUERY + "', '"
            + OmeAdminPermissions.STAFF_QUERY + "')")
    public CommonResult<List<Map<String, Object>>> getSimpleRoleList() {
        return success(rbacService.getSimpleRoleList());
    }

    @GetMapping("/permission-tree")
    @Operation(summary = "获得运营后台权限菜单树")
    @PreAuthorize("@ss.hasPermission('" + OmeAdminPermissions.ROLE_QUERY + "')")
    public CommonResult<List<Map<String, Object>>> getPermissionTree() {
        return success(rbacService.getPermissionTree());
    }

    @PostMapping
    @Operation(summary = "新增运营角色")
    @PreAuthorize("@ss.hasPermission('" + OmeAdminPermissions.ROLE_CREATE + "')")
    public CommonResult<Long> createRole(@Valid @RequestBody OmeAdminRoleSaveReqVO reqVO) {
        return success(rbacService.createRole(reqVO));
    }

    @PutMapping("/{id}")
    @Operation(summary = "修改运营角色及菜单权限")
    @PreAuthorize("@ss.hasPermission('" + OmeAdminPermissions.ROLE_UPDATE + "')")
    public CommonResult<Boolean> updateRole(@PathVariable("id") Long id,
                                           @Valid @RequestBody OmeAdminRoleSaveReqVO reqVO) {
        rbacService.updateRole(id, reqVO);
        return success(true);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除运营角色")
    @PreAuthorize("@ss.hasPermission('" + OmeAdminPermissions.ROLE_DELETE + "')")
    public CommonResult<Boolean> deleteRole(@PathVariable("id") Long id) {
        rbacService.deleteRole(id);
        return success(true);
    }

}

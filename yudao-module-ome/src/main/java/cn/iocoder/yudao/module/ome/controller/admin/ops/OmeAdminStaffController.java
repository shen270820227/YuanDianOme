package cn.iocoder.yudao.module.ome.controller.admin.ops;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.ome.controller.admin.ops.vo.OmeAdminStaffUpdateReqVO;
import cn.iocoder.yudao.module.ome.enums.OmeAdminPermissions;
import cn.iocoder.yudao.module.ome.service.admin.OmeAdminRbacService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 运营账号权限")
@RestController
@RequestMapping("/ome/admin/staff")
@Validated
public class OmeAdminStaffController {

    @Resource
    private OmeAdminRbacService rbacService;

    @PutMapping("/{id}")
    @Operation(summary = "修改运营账号资料、状态和角色")
    @PreAuthorize("@ss.hasPermission('" + OmeAdminPermissions.STAFF_UPDATE + "')")
    public CommonResult<Boolean> updateStaff(@PathVariable("id") Long id,
                                            @Valid @RequestBody OmeAdminStaffUpdateReqVO reqVO) {
        rbacService.updateStaff(id, reqVO);
        return success(true);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除运营账号")
    @PreAuthorize("@ss.hasPermission('" + OmeAdminPermissions.STAFF_DELETE + "')")
    public CommonResult<Boolean> deleteStaff(@PathVariable("id") Long id) {
        rbacService.deleteStaff(id);
        return success(true);
    }

}

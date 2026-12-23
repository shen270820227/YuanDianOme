package cn.iocoder.yudao.module.ome.controller.admin.device;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.ome.controller.admin.device.vo.OmeDevicePageReqVO;
import cn.iocoder.yudao.module.ome.controller.admin.device.vo.OmeDeviceRespVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.device.OmeDeviceDO;
import cn.iocoder.yudao.module.ome.service.device.OmeDeviceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 设备")
@RestController
@RequestMapping("/ome/device")
@Validated
public class OmeDeviceController {

    @Resource
    private OmeDeviceService deviceService;

    @GetMapping("/page")
    @Operation(summary = "获得设备分页")
    @PreAuthorize("@ss.hasPermission('ome:device:query')")
    public CommonResult<PageResult<OmeDeviceRespVO>> getDevicePage(@Valid OmeDevicePageReqVO reqVO) {
        PageResult<OmeDeviceDO> pageResult = deviceService.getDevicePage(reqVO);
        List<OmeDeviceRespVO> list = pageResult.getList().stream()
                .map(deviceService::toDeviceRespVO).toList();
        return success(new PageResult<>(list, pageResult.getTotal()));
    }

    @GetMapping("/get")
    @Operation(summary = "获得设备")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('ome:device:query')")
    public CommonResult<OmeDeviceRespVO> getDevice(@RequestParam("id") Long id) {
        return success(deviceService.toDeviceRespVO(deviceService.getDevice(id)));
    }

}

package cn.iocoder.yudao.module.ome.controller.admin.home;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.ome.controller.admin.home.vo.OmeHomePageReqVO;
import cn.iocoder.yudao.module.ome.controller.admin.home.vo.OmeHomeRespVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.home.OmeHomeDO;
import cn.iocoder.yudao.module.ome.service.home.OmeHomeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 家庭空间")
@RestController
@RequestMapping("/ome/home")
@Validated
public class OmeHomeController {

    @Resource
    private OmeHomeService homeService;

    @GetMapping("/page")
    @Operation(summary = "获得家庭空间分页")
    @PreAuthorize("@ss.hasPermission('ome:home:query')")
    public CommonResult<PageResult<OmeHomeRespVO>> getHomePage(@Valid OmeHomePageReqVO reqVO) {
        PageResult<OmeHomeDO> pageResult = homeService.getHomePage(reqVO);
        return success(BeanUtils.toBean(pageResult, OmeHomeRespVO.class));
    }

}

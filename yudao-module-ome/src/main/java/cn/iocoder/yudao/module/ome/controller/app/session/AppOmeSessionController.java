package cn.iocoder.yudao.module.ome.controller.app.session;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.ome.dal.dataobject.session.OmeFridgeSessionDO;
import cn.iocoder.yudao.module.ome.service.session.OmeFridgeSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 App - 开门会话")
@RestController
@RequestMapping("/ome/sessions")
@Validated
public class AppOmeSessionController {

    @Resource
    private OmeFridgeSessionService sessionService;

    @GetMapping("/{id}")
    @Operation(summary = "查询会话状态")
    public CommonResult<OmeFridgeSessionDO> getSession(@PathVariable("id") Long id) {
        return success(sessionService.getSession(getLoginUserId(), id));
    }

    @PostMapping("/{id}/confirm")
    @Operation(summary = "会话级确认/纠错")
    public CommonResult<Boolean> confirm(@PathVariable("id") Long id) {
        sessionService.confirmSession(getLoginUserId(), id);
        return success(true);
    }
}

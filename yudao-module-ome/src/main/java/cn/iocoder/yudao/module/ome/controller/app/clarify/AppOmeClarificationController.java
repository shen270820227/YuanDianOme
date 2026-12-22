package cn.iocoder.yudao.module.ome.controller.app.clarify;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.ome.controller.app.clarify.vo.AppOmeClarificationAnswerReqVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.clarify.OmeClarificationDO;
import cn.iocoder.yudao.module.ome.service.clarify.OmeClarificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 App - 澄清")
@RestController
@RequestMapping("/ome")
@Validated
public class AppOmeClarificationController {

    @Resource
    private OmeClarificationService clarificationService;

    @GetMapping("/clarifications")
    @Operation(summary = "待确认澄清列表")
    public CommonResult<List<OmeClarificationDO>> list(@RequestParam(value = "homeId", required = false) Long homeId) {
        return success(clarificationService.getPendingList(getLoginUserId(), homeId));
    }

    @PostMapping("/clarifications/{id}/answer")
    @Operation(summary = "App 回答澄清并回写信念状态")
    public CommonResult<Boolean> answer(@PathVariable("id") Long id,
                                        @Valid @RequestBody AppOmeClarificationAnswerReqVO reqVO) {
        clarificationService.answer(getLoginUserId(), id, reqVO);
        return success(true);
    }
}

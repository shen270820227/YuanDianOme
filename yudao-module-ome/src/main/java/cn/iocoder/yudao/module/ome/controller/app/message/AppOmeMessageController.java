package cn.iocoder.yudao.module.ome.controller.app.message;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.ome.dal.dataobject.message.OmeMessageDO;
import cn.iocoder.yudao.module.ome.service.message.OmeMessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 App - 消息")
@RestController
@RequestMapping("/ome/message")
@Validated
public class AppOmeMessageController {

    @Resource
    private OmeMessageService messageService;

    @GetMapping("/list")
    @Operation(summary = "获得消息列表")
    public CommonResult<List<OmeMessageDO>> getMessageList() {
        return success(messageService.getMessageList(getLoginUserId()));
    }

    @PutMapping("/read")
    @Operation(summary = "标记消息已读")
    @Parameter(name = "id", description = "编号", required = true)
    public CommonResult<Boolean> markRead(@RequestParam("id") Long id) {
        messageService.markRead(getLoginUserId(), id);
        return success(true);
    }

    @PutMapping("/read-all")
    @Operation(summary = "全部标记已读")
    public CommonResult<Boolean> markAllRead() {
        messageService.markAllRead(getLoginUserId());
        return success(true);
    }

}

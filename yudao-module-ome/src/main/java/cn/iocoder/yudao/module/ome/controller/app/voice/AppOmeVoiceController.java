package cn.iocoder.yudao.module.ome.controller.app.voice;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.ome.controller.app.voice.vo.AppOmeVoiceTextReqVO;
import cn.iocoder.yudao.module.ome.dal.dataobject.voice.OmeVoiceInteractionDO;
import cn.iocoder.yudao.module.ome.service.voice.OmeVoiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 App - 语音")
@RestController
@RequestMapping("/ome/voice")
@Validated
public class AppOmeVoiceController {

    @Resource
    private OmeVoiceService voiceService;

    @PostMapping("/text")
    @Operation(summary = "语音文本入口")
    public CommonResult<OmeVoiceInteractionDO> text(@Valid @RequestBody AppOmeVoiceTextReqVO reqVO) {
        return success(voiceService.handleText(getLoginUserId(), reqVO));
    }
}

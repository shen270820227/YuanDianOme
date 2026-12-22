package cn.iocoder.yudao.module.infra.controller.admin.sse;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.sse.config.SseProperties;
import cn.iocoder.yudao.framework.sse.core.sender.SseMessageSender;
import cn.iocoder.yudao.framework.websocket.config.WebSocketProperties;
import cn.iocoder.yudao.module.infra.controller.admin.sse.vo.SseConfigRespVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 管理后台 - SSE 配置
 *
 * 与 starter 中的 {@link cn.iocoder.yudao.framework.sse.core.controller.SseController} 职责不同：
 * 1. starter 的 SseController：裸路径 /infra/sse/connect、/infra/sse/close，负责建立和关闭连接，管理端与用户端共用
 * 2. 本类：/admin-api/infra/sse/get-config，提供前端配置
 */
@Tag(name = "管理后台 - SSE")
@RestController("infraSseController")
@RequestMapping("/infra/sse")
@Validated
public class SseController {

    @SuppressWarnings("SpringJavaAutowiredFieldsWarningInspection")
    @Autowired(required = false) // 由于 yudao.websocket.enable 配置项，可以关闭 WebSocket 的功能，所以这里只能不强制注入
    private WebSocketProperties webSocketProperties;

    @SuppressWarnings("SpringJavaAutowiredFieldsWarningInspection")
    @Autowired(required = false) // 由于 yudao.sse.enable 配置项默认关闭 SSE 的功能，所以这里只能不强制注入
    private SseProperties sseProperties;

    @SuppressWarnings("SpringJavaAutowiredFieldsWarningInspection")
    @Autowired(required = false)
    private SseMessageSender sseMessageSender;

    @GetMapping("/get-config")
    @Operation(summary = "获得 SSE 配置", description = "SSE 页面建立连接使用；通知推送弹窗也通过 websocketEnabled、sseEnabled 判断可选的推送方式")
    public CommonResult<SseConfigRespVO> getSseConfig() {
        SseConfigRespVO respVO = new SseConfigRespVO();
        respVO.setWebsocketEnabled(webSocketProperties != null);
        respVO.setSseEnabled(sseMessageSender != null);
        if (sseProperties != null) {
            respVO.setSsePath(sseProperties.getPath());
            respVO.setSseHeartbeatInterval(sseProperties.getHeartbeatInterval().toMillis());
            respVO.setSseRetryInterval(sseProperties.getRetryInterval().toMillis());
        }
        return success(respVO);
    }

}

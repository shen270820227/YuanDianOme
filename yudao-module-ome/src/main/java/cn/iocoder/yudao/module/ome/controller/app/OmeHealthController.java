package cn.iocoder.yudao.module.ome.controller.app;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "用户 App - 健康检查")
@RestController
@RequestMapping("/ome/health")
@Validated
public class OmeHealthController {

    @GetMapping
    @PermitAll
    @Operation(summary = "服务健康检查")
    public CommonResult<Map<String, String>> health() {
        return success(Map.of("status", "ok", "service", "yuandianome-backend"));
    }

}

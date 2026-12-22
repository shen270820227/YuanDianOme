package cn.iocoder.yudao.module.ome.controller.app.decision;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.ome.service.commerce.OmeShoppingListService;
import cn.iocoder.yudao.module.ome.service.decision.OmeDecisionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "用户 App - 决策与清单")
@RestController
@RequestMapping("/ome")
@Validated
public class AppOmeDecisionController {

    @Resource
    private OmeDecisionService decisionService;
    @Resource
    private OmeShoppingListService shoppingListService;

    @GetMapping("/recipes/daily-suggestions")
    @Operation(summary = "今日搭配，临期优先")
    public CommonResult<List<Map<String, Object>>> dailySuggestions(@RequestParam(value = "homeId", required = false) Long homeId) {
        return success(decisionService.dailySuggestions(getLoginUserId(), homeId));
    }

    @PostMapping("/recipes/check-dish")
    @Operation(summary = "点菜：现有/缺少/置信度说明")
    public CommonResult<Map<String, Object>> checkDish(@RequestParam(value = "homeId", required = false) Long homeId,
                                                      @RequestBody Map<String, String> body) {
        return success(decisionService.checkDish(getLoginUserId(), homeId, body.get("dish")));
    }

    @PostMapping("/shopping-list/generate")
    @Operation(summary = "按缺料生成购物清单")
    public CommonResult<Object> generate(@RequestParam(value = "homeId", required = false) Long homeId,
                                         @RequestBody(required = false) Map<String, List<String>> body) {
        List<String> missing = body == null ? List.of() : body.getOrDefault("missing", List.of());
        return success(shoppingListService.generate(getLoginUserId(), homeId, missing));
    }

    @GetMapping("/shopping-list")
    @Operation(summary = "当前购物清单")
    public CommonResult<Map<String, Object>> shoppingList(@RequestParam(value = "homeId", required = false) Long homeId) {
        return success(shoppingListService.getCurrent(getLoginUserId(), homeId));
    }
}

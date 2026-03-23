package com.qukuailian.drp.common.controller;

import com.qukuailian.drp.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 系统接口控制器。
 * 负责接收 HTTP 请求、做参数校验与参数转换，并调用对应 Service 返回统一结果。
 */
@Tag(name = "系统接口")
@RestController
@RequestMapping("/api")
public class HealthController {

    /**
     * 健康检查。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "健康检查")
    @GetMapping("/health")
    public Result<String> health() {
        return Result.ok("ok");
    }
}

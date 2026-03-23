package com.qukuailian.drp.modules.auth.controller;

import com.qukuailian.drp.common.result.Result;
import com.qukuailian.drp.modules.auth.dto.LoginRequest;
import com.qukuailian.drp.modules.auth.dto.LoginResponse;
import com.qukuailian.drp.modules.auth.dto.RegisterRequest;
import com.qukuailian.drp.modules.auth.dto.UpdateUserRequest;
import com.qukuailian.drp.modules.auth.entity.SysUser;
import com.qukuailian.drp.modules.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

/**
 * 认证模块控制器。
 * 负责接收 HTTP 请求、做参数校验与参数转换，并调用对应 Service 返回统一结果。
 */
@Tag(name = "认证模块")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Resource
    private AuthService authService;

    /**
     * 注册。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "注册")
    @PostMapping("/register")
    public Result<SysUser> register(@Validated @RequestBody RegisterRequest req) {
        return Result.ok(authService.register(req));
    }

    /**
     * 登录。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "登录")
    @PostMapping("/login")
    public Result<LoginResponse> login(@Validated @RequestBody LoginRequest req) {
        return Result.ok(authService.login(req));
    }

    /**
     * 当前用户信息。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "当前用户信息")
    @GetMapping("/me")
    public Result<SysUser> me() {
        return Result.ok(authService.getCurrentUser());
    }

    /**
     * 更新当前用户信息。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "更新当前用户信息")
    @PutMapping("/me")
    public Result<SysUser> updateProfile(@Validated @RequestBody UpdateUserRequest req) {
        return Result.ok(authService.updateProfile(req));
    }
}

package com.qukuailian.drp.modules.pki.controller;

import com.qukuailian.drp.common.auth.UserContext;
import com.qukuailian.drp.common.result.Result;
import com.qukuailian.drp.modules.auth.entity.SysUserCert;
import com.qukuailian.drp.modules.pki.service.CertService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * PKI证书模块控制器。
 * 负责接收 HTTP 请求、做参数校验与参数转换，并调用对应 Service 返回统一结果。
 */
@Tag(name = "PKI证书模块")
@RestController
@RequestMapping("/api/pki")
public class PkiController {

    @Resource
    private CertService certService;

    /**
     * 为用户签发证书。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "为用户签发证书")
    @PostMapping("/issue/{userId}")
    public Result<SysUserCert> issue(@PathVariable("userId") Long userId) {
        return Result.ok(certService.issueCertificate(userId));
    }

    /**
     * 绑定浏览器公钥并签发证书。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "绑定浏览器公钥并签发证书")
    @PostMapping("/bind-public-key")
    public Result<SysUserCert> bindPublicKey(@RequestBody Map<String, String> body) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.fail(401, "未登录");
        }
        String publicKeyPem = body.get("publicKeyPem");
        return Result.ok(certService.bindPublicKey(userId, publicKeyPem));
    }

    /**
     * 吊销证书。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "吊销证书")
    @PostMapping("/revoke/{certId}")
    public Result<Void> revoke(@PathVariable("certId") Long certId) {
        certService.revokeCertificate(certId);
        return Result.ok(null);
    }

    /**
     * 获取当前有效证书。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "获取当前有效证书")
    @GetMapping("/active/{userId}")
    public Result<SysUserCert> getActive(@PathVariable("userId") Long userId) {
        return Result.ok(certService.getActiveCertByUserId(userId));
    }

    /**
     * 获取我的签名记录。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "获取我的签名记录")
    @GetMapping("/signature-logs")
    public Result<List<Map<String, Object>>> getMySignatureLogs() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.fail(401, "未登录");
        }
        return Result.ok(certService.getUserSignatureLogs(userId));
    }
}

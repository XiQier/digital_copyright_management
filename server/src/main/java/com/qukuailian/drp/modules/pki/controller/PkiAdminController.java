package com.qukuailian.drp.modules.pki.controller;

import com.qukuailian.drp.common.result.Result;
import com.qukuailian.drp.modules.auth.entity.SysUserCert;
import com.qukuailian.drp.modules.pki.service.CertService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

/**
 * PKI管理（管理员）控制器。
 * 负责接收 HTTP 请求、做参数校验与参数转换，并调用对应 Service 返回统一结果。
 */
@Tag(name = "PKI管理（管理员）")
@RestController
@RequestMapping("/api/admin/certs")
public class PkiAdminController {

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
     * 获取用户当前有效证书。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "获取用户当前有效证书")
    @GetMapping("/user/{userId}/active")
    public Result<SysUserCert> getActiveCert(@PathVariable("userId") Long userId) {
        return Result.ok(certService.getActiveCertByUserId(userId));
    }
}

package com.qukuailian.drp.modules.auth.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qukuailian.drp.common.auth.UserContext;
import com.qukuailian.drp.common.exception.BusinessException;
import com.qukuailian.drp.common.exception.ErrorCode;
import com.qukuailian.drp.common.result.Result;
import com.qukuailian.drp.modules.auth.entity.SysUser;
import com.qukuailian.drp.modules.auth.entity.SysUserCert;
import com.qukuailian.drp.modules.auth.mapper.SysUserMapper;
import com.qukuailian.drp.modules.auth.mapper.SysUserCertMapper;
import com.qukuailian.drp.modules.notification.service.NotificationService;
import com.qukuailian.drp.modules.pki.service.CertService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 管理员用户审核控制器。
 * 负责接收 HTTP 请求、做参数校验与参数转换，并调用对应 Service 返回统一结果。
 */
@Tag(name = "管理员用户审核")
@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private static final Logger log = LoggerFactory.getLogger(AdminUserController.class);

    @Resource
    private SysUserMapper userMapper;

    @Resource
    private SysUserCertMapper certMapper;

    @Resource
    private CertService certService;

    @Resource
    private NotificationService notificationService;

    /**
     * 待审核用户列表。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "待审核用户列表")
    @GetMapping
    public Result<Page<Map<String, Object>>> listPendingUsers(
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "page", defaultValue = "1") Long page,
            @RequestParam(value = "pageSize", defaultValue = "20") Long pageSize) {
        
        // 权限检查：只有管理员可以访问
        if (!"ADMIN".equals(UserContext.getRole())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }

        LambdaQueryWrapper<SysUser> query = new LambdaQueryWrapper<SysUser>()
                .eq(status != null, SysUser::getStatus, status)
                .orderByDesc(SysUser::getCreatedAt);

        Page<SysUser> userPage = new Page<>(page, pageSize);
        Page<SysUser> resultPage = userMapper.selectPage(userPage, query);
        
        // 为每个用户查询证书状态
        Page<Map<String, Object>> result = new Page<>(resultPage.getCurrent(), resultPage.getSize(), resultPage.getTotal());
        result.setRecords(resultPage.getRecords().stream().map(user -> {
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", user.getId());
            userMap.put("userId", user.getId());
            userMap.put("username", user.getUsername());
            userMap.put("realName", user.getRealName());
            userMap.put("idNumber", user.getIdNoHash());
            userMap.put("role", user.getRole());
            userMap.put("status", user.getStatus());
            userMap.put("creditScore", user.getCreditScore());
            userMap.put("frozenUntil", user.getFrozenUntil());
            userMap.put("createdAt", user.getCreatedAt());
            userMap.put("updatedAt", user.getUpdatedAt());
            
            // 查询用户的最新证书（按创建时间倒序，取最新的）
            SysUserCert cert = certMapper.selectOne(
                new LambdaQueryWrapper<SysUserCert>()
                    .eq(SysUserCert::getUserId, user.getId())
                    .orderByDesc(SysUserCert::getCreatedAt)
                    .last("LIMIT 1")
            );
            
            if (cert != null) {
                // 根据证书的实际状态设置
                log.debug("User {} has cert with status: {}", user.getId(), cert.getStatus());
                userMap.put("certStatus", cert.getStatus());
            } else {
                // 没有证书，设置为待签发
                log.debug("User {} has no cert", user.getId());
                userMap.put("certStatus", "PENDING");
            }
            
            return userMap;
        }).toList());
        
        return Result.ok(result);
    }

    /**
     * 审核通过并签发证书。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "审核通过并签发证书")
    @PostMapping("/{userId}/approve")
    @Transactional(rollbackFor = Exception.class)
    public Result<Map<String, Object>> approveUser(
            @PathVariable("userId") Long userId,
            @RequestParam(value = "certExpireDays", required = false, defaultValue = "365") Integer certExpireDays) {
        
        // 权限检查
        if (!"ADMIN".equals(UserContext.getRole())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }

        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "用户不存在");
        }

        if (!"PENDING".equals(user.getStatus())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "用户状态不是待审核，无法审核");
        }

        // 更新用户状态为 ACTIVE
        user.setStatus("ACTIVE");
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);

        // 自动签发证书
        SysUserCert cert = certService.issueCertificate(userId);

        // 发送站内信通知用户
        notificationService.sendNotification(userId,
            "实名审核通过",
            "您的实名认证已通过审核，数字证书已签发，请前往个人中心查看。");

        Map<String, Object> result = new HashMap<>();
        result.put("userId", userId);
        result.put("userStatus", user.getStatus());
        result.put("certId", cert.getId());
        result.put("certFingerprint", cert.getFingerprintSha256());
        result.put("issuedAt", cert.getIssuedAt());
        result.put("expiresAt", cert.getExpiresAt());

        return Result.ok(result);
    }

    /**
     * 审核拒绝。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "审核拒绝")
    @PostMapping("/{userId}/reject")
    public Result<Void> rejectUser(
            @PathVariable("userId") Long userId,
            @RequestParam(value = "reason", required = false) String reason) {
        
        // 权限检查
        if (!"ADMIN".equals(UserContext.getRole())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }

        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "用户不存在");
        }

        if (!"PENDING".equals(user.getStatus())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "用户状态不是待审核，无法审核");
        }

        // 更新用户状态为 REJECTED
        user.setStatus("REJECTED");
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);

        // 发送站内信通知用户
        String reasonText = reason != null && !reason.isEmpty() ? reason : "未说明";
        notificationService.sendNotification(userId,
            "实名审核未通过",
            "您的实名认证申请未通过审核。原因：" + reasonText + "。如有疑问请联系管理员。");

        return Result.ok(null);
    }

    /**
     * 冻结用户账号。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "冻结用户账号")
    @PostMapping("/{userId}/freeze")
    public Result<Void> freezeUser(
            @PathVariable("userId") Long userId,
            @RequestParam(value = "days", required = false, defaultValue = "30") Integer days) {
        
        // 权限检查
        if (!"ADMIN".equals(UserContext.getRole())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }

        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "用户不存在");
        }

        if ("FROZEN".equals(user.getStatus())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "用户已被冻结");
        }

        // 更新用户状态为 FROZEN，并设置冻结到期时间
        user.setStatus("FROZEN");
        user.setFrozenUntil(LocalDateTime.now().plusDays(days));
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);

        log.info("User {} frozen until {}", userId, user.getFrozenUntil());
        return Result.ok(null);
    }

    /**
     * 解冻用户账号。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "解冻用户账号")
    @PostMapping("/{userId}/unfreeze")
    public Result<Void> unfreezeUser(@PathVariable("userId") Long userId) {
        
        // 权限检查
        if (!"ADMIN".equals(UserContext.getRole())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }

        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "用户不存在");
        }

        if (!"FROZEN".equals(user.getStatus())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "用户未被冻结");
        }

        // 更新用户状态为 ACTIVE，并清除冻结到期时间
        user.setStatus("ACTIVE");
        user.setFrozenUntil(null);
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);

        log.info("User {} unfrozen", userId);
        return Result.ok(null);
    }

    /**
     * 获取用户详情。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "获取用户详情")
    @GetMapping("/{userId}")
    public Result<Map<String, Object>> getUserDetail(@PathVariable("userId") Long userId) {
        // 权限检查
        if (!"ADMIN".equals(UserContext.getRole())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }

        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "用户不存在");
        }

        // 查询用户的最新证书（按创建时间倒序，取最新的）
        SysUserCert cert = certMapper.selectOne(
            new LambdaQueryWrapper<SysUserCert>()
                .eq(SysUserCert::getUserId, userId)
                .orderByDesc(SysUserCert::getCreatedAt)
                .last("LIMIT 1")
        );
        
        log.debug("Querying cert for userId: {}, found cert: {}", userId, cert != null ? cert.getStatus() : "null");
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", user.getId());
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("realName", user.getRealName());
        result.put("idNumber", user.getIdNoHash() != null ? user.getIdNoHash() : ""); // 注意：这里是哈希值，实际应该脱敏显示
        result.put("email", user.getEmail());
        result.put("role", user.getRole());
        result.put("status", user.getStatus());
        result.put("creditScore", user.getCreditScore());
        result.put("frozenUntil", user.getFrozenUntil());
        result.put("createdAt", user.getCreatedAt());
        result.put("updatedAt", user.getUpdatedAt());
        
        // 证书信息
        if (cert != null) {
            // 根据证书的实际状态设置
            log.debug("Setting certStatus to: {}", cert.getStatus());
            result.put("certStatus", cert.getStatus());
            result.put("issuer", "数字版权平台 CA");
            result.put("certFp", cert.getFingerprintSha256());
            result.put("certExpiry", cert.getExpiresAt());
            result.put("certIssuedAt", cert.getIssuedAt());
        } else {
            // 没有证书，设置为待签发
            log.debug("No cert found, setting certStatus to PENDING");
            result.put("certStatus", "PENDING");
        }

        return Result.ok(result);
    }
}

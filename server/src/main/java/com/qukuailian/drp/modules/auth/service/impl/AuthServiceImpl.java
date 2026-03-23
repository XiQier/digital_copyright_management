package com.qukuailian.drp.modules.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qukuailian.drp.common.auth.UserContext;
import com.qukuailian.drp.common.config.JwtProperties;
import com.qukuailian.drp.common.exception.BusinessException;
import com.qukuailian.drp.common.exception.ErrorCode;
import com.qukuailian.drp.common.utils.JwtUtil;
import com.qukuailian.drp.modules.auth.dto.LoginRequest;
import com.qukuailian.drp.modules.auth.dto.LoginResponse;
import com.qukuailian.drp.modules.auth.dto.RegisterRequest;
import com.qukuailian.drp.modules.auth.dto.UpdateUserRequest;
import com.qukuailian.drp.modules.auth.entity.SysUser;
import com.qukuailian.drp.modules.auth.mapper.SysUserMapper;
import com.qukuailian.drp.modules.auth.service.AuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.security.MessageDigest;
import java.time.LocalDateTime;
/**
 * 认证与账户服务实现。
 * 负责注册、登录、读取当前用户信息以及资料更新，
 * 是整个平台身份体系和 JWT 登录态的核心入口。
 */
@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    @Resource
    private SysUserMapper userMapper;

    @Resource
    private JwtProperties jwtProperties;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    /**
     * 登录入口。
     * 先校验用户名、密码和账户状态，再生成 JWT 返回给前端；
     * 这里返回的是“最小登录态”，完整资料由后续接口再回表查询。
     */
    @Override
    public LoginResponse login(LoginRequest req) {
        String username = req.getUsername();
        String password = req.getPassword();

        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username));

        if (user == null || !passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户名或密码错误");
        }

        if ("DISABLED".equals(user.getStatus())) {
            throw new BusinessException(ErrorCode.FORBIDDEN_ERROR, "账号已被禁用");
        }

        if ("PENDING".equals(user.getStatus())) {
            throw new BusinessException(ErrorCode.FORBIDDEN_ERROR, "账号待审核，请等待管理员审核通过");
        }

        if ("REJECTED".equals(user.getStatus())) {
            throw new BusinessException(ErrorCode.FORBIDDEN_ERROR, "账号审核未通过，无法登录");
        }

        String token = JwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole(), jwtProperties);

        return LoginResponse.builder()
                .token(token)
                .userId(user.getId())
                .username(user.getUsername())
                .role(user.getRole())
                .build();
    }
    /**
     * 注册新用户。
     * 该方法会做用户名唯一性检查、密码哈希、敏感身份信息摘要化，
     * 并初始化新账户的角色、状态与时间字段。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public SysUser register(RegisterRequest req) {
        String username = req.getUsername();
        
        // 检查用户名是否已存在
        Long count = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username));
        if (count > 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户名已存在");
        }

        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        user.setRealName(req.getRealName());
        user.setRole(req.getRole());
        user.setStatus("PENDING"); // 注册后默认等待管理员审核
        user.setCreditScore(100);
        
        // 处理证件号码：如果提供了，则计算 SHA-256 哈希存储
        if (req.getIdNumber() != null && !req.getIdNumber().trim().isEmpty()) {
            try {
                String idHash = calculateSHA256(req.getIdNumber());
                user.setIdNoHash(idHash);
            } catch (Exception e) {
                log.warn("计算证件号码哈希失败: {}", e.getMessage());
                // 如果哈希计算失败，不设置 idNoHash，允许注册继续
            }
        }
        
        // 处理邮箱
        if (req.getEmail() != null && !req.getEmail().trim().isEmpty()) {
            user.setEmail(req.getEmail().trim());
        }
        
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        userMapper.insert(user);
        return user;
    }
    /**
     * 读取当前登录用户完整资料。
     * UserContext 里只保存轻量身份，因此这里仍需要根据 userId 回表查询。
     */
    @Override
    public SysUser getCurrentUser() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        return userMapper.selectById(userId);
    }
    /**
     * 更新当前用户资料。
     * 这里只处理允许用户自行修改的字段，
     * 同时在涉及敏感信息时重新计算摘要，避免明文入库。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public SysUser updateProfile(UpdateUserRequest req) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }

        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "用户不存在");
        }

        // 更新邮箱（如果提供）
        if (req.getEmail() != null) {
            String email = req.getEmail().trim();
            if (email.isEmpty()) {
                user.setEmail(null);
            } else {
                user.setEmail(email);
            }
        }

        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);

        log.info("User {} updated profile", userId);
        return user;
    }
    /**
     * 对敏感字符串做 SHA-256 摘要。
     * 常用于身份证号等敏感字段脱敏存储，避免数据库直接保存原文。
     */
    private String calculateSHA256(String data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "SHA-256算法初始化失败");
        }
    }
}

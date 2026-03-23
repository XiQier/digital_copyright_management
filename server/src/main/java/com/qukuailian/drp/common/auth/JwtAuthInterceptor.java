package com.qukuailian.drp.common.auth;

import com.qukuailian.drp.common.config.JwtProperties;
import com.qukuailian.drp.common.exception.BusinessException;
import com.qukuailian.drp.common.exception.ErrorCode;
import com.qukuailian.drp.common.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
/**
 * JWT 认证拦截器。
 * 主要职责是从请求头中解析 Bearer Token，构造当前登录用户上下文，
 * 并对公开只读的作品接口保留匿名访问能力。
 */
@Component
public class JwtAuthInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthInterceptor.class);

    @Resource
    private JwtProperties jwtProperties;
    /**
     * 在请求进入 Controller 之前执行认证。
     * 这里会先放行 OPTIONS 预检请求，再判断当前接口是否允许匿名访问；
     * 如果必须登录，则解析 JWT 并把轻量登录态写入 UserContext。
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String path = request.getRequestURI();
        boolean isPublicWorksRead = "GET".equalsIgnoreCase(request.getMethod())
                && (path != null && (path.equals("/api/works") || path.startsWith("/api/works/")));

        String authHeader = request.getHeader("Authorization");
        if (!StringUtils.hasText(authHeader) || !authHeader.startsWith("Bearer ")) {
            // 作品列表、作品详情 GET 允许匿名访问
            if (isPublicWorksRead) {
                return true;
            }
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }

        String token = authHeader.substring(7);
        try {
            Claims claims = JwtUtil.parse(token, jwtProperties);
            LoginUser loginUser = LoginUser.builder()
                    .userId(Long.parseLong(claims.getSubject()))
                    .username(claims.get("username", String.class))
                    .role(claims.get("role", String.class))
                    .build();
            UserContext.set(loginUser);
            return true;
        } catch (Exception e) {
            log.warn("JWT validation failed: {}", e.getMessage());
            // 对于允许匿名访问的公开接口，即使token无效也允许继续访问
            if (isPublicWorksRead) {
                return true;
            }
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "令牌无效或已过期");
        }
    }
    /**
     * 请求完成后清理 ThreadLocal 中的登录态。
     * 这样可以避免线程池复用时把上一个请求的用户信息带到下一个请求里。
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }
}

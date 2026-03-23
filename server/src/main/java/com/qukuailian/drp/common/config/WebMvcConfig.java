package com.qukuailian.drp.common.config;

import com.qukuailian.drp.common.auth.JwtAuthInterceptor;
import com.qukuailian.drp.common.auth.SignatureInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC 配置类。
 * 负责统一注册跨域规则与请求拦截器，是请求处理链的重要装配点。
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private JwtAuthInterceptor jwtAuthInterceptor;

    @Autowired
    private SignatureInterceptor signatureInterceptor;

    // CORS 配置已移至 SecurityConfig，此处保留作为备用
    // 如果 Spring Security 未启用，此配置会生效
    /**
     * 注册跨域映射规则。
     * 这样前端应用在开发环境和联调环境下可以正常访问后端接口。
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns("*") // 允许所有来源，生产环境应指定具体域名
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    /**
     * 注册 MVC 拦截器。
     * 这里会把 JWT 认证和数字签名校验等拦截器接入到请求处理链中。
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // JWT 认证拦截器
        registry.addInterceptor(jwtAuthInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/auth/login",
                        "/api/auth/register",
                        "/api/health",
                        "/doc.html",
                        "/swagger-ui/**",
                        "/v3/api-docs/**",
                        "/webjars/**"
                );

        // 签名验证拦截器（通过 @SignatureRequired 注解控制）
        registry.addInterceptor(signatureInterceptor)
                .addPathPatterns("/api/**");
    }
}

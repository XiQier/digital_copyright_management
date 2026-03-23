package com.qukuailian.drp.common.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 可重复读取请求体过滤器。
 * 用于在进入拦截器和控制器前包装请求体，解决 InputStream 只能消费一次的问题。
 */
@Component
public class RepeatableRequestFilter extends OncePerRequestFilter {

    /**
     * 执行一次过滤逻辑。
     * 如果当前请求满足包装条件，就会把原始请求替换成可重复读取的包装对象。
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (shouldWrap(request) && !(request instanceof RepeatableRequestWrapper)) {
            filterChain.doFilter(new RepeatableRequestWrapper(request), response);
            return;
        }
        filterChain.doFilter(request, response);
    }

    /**
     * 判断当前请求是否需要包装。
     * 通常只对包含请求体的 JSON/XML 写操作启用，避免对所有请求都增加额外开销。
     */
    private boolean shouldWrap(HttpServletRequest request) {
        String method = request.getMethod();
        if (!"POST".equalsIgnoreCase(method)
                && !"PUT".equalsIgnoreCase(method)
                && !"PATCH".equalsIgnoreCase(method)) {
            return false;
        }

        String contentType = request.getContentType();
        if (contentType == null) {
            return false;
        }

        String normalized = contentType.toLowerCase();
        return normalized.contains("application/json")
                || normalized.contains("text/plain")
                || normalized.contains("application/xml");
    }
}

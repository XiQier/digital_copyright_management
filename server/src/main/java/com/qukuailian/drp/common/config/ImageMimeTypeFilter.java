package com.qukuailian.drp.common.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 图片 MIME 类型过滤器
 * 为 .jfif 等特殊图片格式设置正确的 Content-Type
 */
/**
 * 图片 MIME 类型过滤器。
 * 用于在文件上传或访问过程中补充、校正图片请求相关的 MIME 处理逻辑。
 */
@Component
@Order(1)
public class ImageMimeTypeFilter implements Filter {

    /**
     * 执行过滤逻辑。
     * 在继续传递请求前，对图片内容类型做必要判断与兼容处理。
     */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        String requestURI = httpRequest.getRequestURI();
        
        // 只处理上传文件的请求路径
        if (requestURI != null && requestURI.startsWith("/uploads/")) {
            String lowerURI = requestURI.toLowerCase();
            
            // 为 .jfif 文件设置正确的 MIME 类型（JFIF 是 JPEG 的一种变体）
            if (lowerURI.endsWith(".jfif")) {
                httpResponse.setContentType("image/jpeg");
            }
            // 为其他常见图片格式设置 MIME 类型（确保兼容性）
            else if (lowerURI.endsWith(".jpg") || lowerURI.endsWith(".jpeg")) {
                httpResponse.setContentType("image/jpeg");
            } else if (lowerURI.endsWith(".png")) {
                httpResponse.setContentType("image/png");
            } else if (lowerURI.endsWith(".gif")) {
                httpResponse.setContentType("image/gif");
            } else if (lowerURI.endsWith(".webp")) {
                httpResponse.setContentType("image/webp");
            } else if (lowerURI.endsWith(".bmp")) {
                httpResponse.setContentType("image/bmp");
            }
        }
        
        chain.doFilter(request, response);
    }
}

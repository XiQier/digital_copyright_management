package com.qukuailian.drp.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

/**
 * 文件访问配置类。
 * 负责把上传目录映射成可通过 HTTP 访问的静态资源路径。
 */
@Configuration
public class FileConfig implements WebMvcConfigurer {

    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 注册静态资源处理器。
     * 这样上传后的文件可以通过约定好的 URL 路径被前端访问。
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 映射文件上传路径到 /uploads/** 访问路径
        File file = new File(uploadPath);
        String absolutePath = file.getAbsolutePath();
        if (!absolutePath.endsWith(File.separator)) {
            absolutePath += File.separator;
        }
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + absolutePath);
    }
}

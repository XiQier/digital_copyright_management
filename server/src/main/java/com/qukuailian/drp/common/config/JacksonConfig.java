package com.qukuailian.drp.common.config;

import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Jackson 配置：将 Long 类型序列化为 String，避免前端 JavaScript 大整数精度丢失。
 * JavaScript Number 只能安全表示 2^53-1 以内的整数，雪花 ID 会超出此范围。
 */
/**
 * Jackson 序列化配置类。
 * 用于统一日期时间等对象的 JSON 序列化行为。
 */
@Configuration
public class JacksonConfig {

    /**
     * 注册 Jackson 自定义配置。
     * 通过这个 Bean 可以集中控制全局 JSON 输出格式。
     */
    @Bean
    public Jackson2ObjectMapperBuilderCustomizer jackson2ObjectMapperBuilderCustomizer() {
        return builder -> {
            SimpleModule module = new SimpleModule();
            module.addSerializer(Long.class, ToStringSerializer.instance);
            module.addSerializer(Long.TYPE, ToStringSerializer.instance);
            builder.modulesToInstall(module);
        };
    }
}

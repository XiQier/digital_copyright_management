package com.qukuailian.drp;

import com.qukuailian.drp.common.config.JwtProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * Spring Boot 应用启动入口。
 * 负责装配整个数字版权平台后端，并在 main 方法中启动 Spring 容器。
 */
@SpringBootApplication
@EnableConfigurationProperties(JwtProperties.class)
public class DigitalRightsPlatformApplication {

    /**
     * 程序主入口。
     * 执行后会初始化 Spring Boot 容器、自动装配 Bean，并开始监听 Web 请求。
     */
    public static void main(String[] args) {
        SpringApplication.run(DigitalRightsPlatformApplication.class, args);
    }
}

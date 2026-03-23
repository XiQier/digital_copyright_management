package com.qukuailian.drp.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI 文档配置类。
 * 用于声明接口文档标题、版本和描述信息，方便联调与学习。
 */
@Configuration
public class OpenApiConfig {

    /**
     * 构建 OpenAPI 文档对象。
     * 接口调试平台会据此展示项目的元信息和接口分组。
     */
    @Bean
    public OpenAPI springShopOpenAPI() {
        return new OpenAPI()
                .info(new Info().title("数字作品确权与授权交易平台 API")
                        .description("基于区块链与 PKI 的数字作品确权与授权交易系统后端接口文档")
                        .version("v1.0")
                        .contact(new Contact().name("Development Team"))
                        .license(new License().name("Apache 2.0").url("http://springdoc.org")));
    }
}

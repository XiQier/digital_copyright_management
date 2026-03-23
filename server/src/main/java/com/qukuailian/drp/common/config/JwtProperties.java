package com.qukuailian.drp.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * JWT 配置属性对象。
 * 用于绑定 application.yml 中的密钥和过期时间等配置项。
 */
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {
    /** Base64 encoded secret */
    private String secret;
    /** seconds */
    private long expiration;

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public long getExpiration() {
        return expiration;
    }

    public void setExpiration(long expiration) {
        this.expiration = expiration;
    }
}

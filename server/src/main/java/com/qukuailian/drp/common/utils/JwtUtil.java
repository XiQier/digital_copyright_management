package com.qukuailian.drp.common.utils;

import com.qukuailian.drp.common.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * JWT 工具类。
 * 集中封装令牌生成、解析和密钥构造逻辑，避免这些安全细节散落在业务代码中。
 */
public class JwtUtil {

    /**
     * 禁止实例化。
     * 该类只提供静态工具方法，不需要创建对象。
     */
    private JwtUtil() {
    }

    /**
     * 生成 JWT。
     * 会把用户主键、用户名和角色等最小登录态写入令牌载荷。
     */
    public static String generateToken(Long userId, String username, String role, JwtProperties props) {
        long now = System.currentTimeMillis();
        Date issuedAt = new Date(now);
        Date expiration = new Date(now + props.getExpiration() * 1000);

        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("username", username)
                .claim("role", role)
                .issuedAt(issuedAt)
                .expiration(expiration)
                .signWith(getKey(props))
                .compact();
    }

    /**
     * 解析并校验 JWT。
     * 若签名无效或已过期，这一步会直接抛出异常。
     */
    public static Claims parse(String token, JwtProperties props) {
        return Jwts.parser()
                .verifyWith(getKey(props))
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 根据配置构造签名密钥。
     * 项目里使用配置文件中的 Base64 密钥生成 HMAC 所需的 SecretKey。
     */
    private static SecretKey getKey(JwtProperties props) {
        byte[] keyBytes = Decoders.BASE64.decode(props.getSecret());
        return Keys.hmacShaKeyFor(keyBytes);
    }
}

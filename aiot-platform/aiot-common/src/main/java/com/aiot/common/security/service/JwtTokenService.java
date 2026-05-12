package com.aiot.common.security.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT令牌工具类
 * 提供令牌的生成、验证、解析功能
 */
@Slf4j
@Component
public class JwtTokenService {

    /**
     * JWT签名密钥
     */
    @Value("${jwt.secret:aiot-platform-secret-key-for-jwt-token-signing-2024}")
    private String secret;

    /**
     * 令牌过期时间（毫秒）- 默认24小时
     */
    @Value("${jwt.expiration:86400000}")
    private Long expiration;

    /**
     * 刷新令牌过期时间（毫秒）- 默认7天
     */
    @Value("${jwt.refresh-expiration:604800000}")
    private Long refreshExpiration;

    /**
     * 令牌前缀
     */
    @Value("${jwt.token-prefix:Bearer}")
    private String tokenPrefix;

    /**
     * 令牌头名称
     */
    @Value("${jwt.header-name:Authorization}")
    private String headerName;

    /**
     * 签名密钥对象
     */
    private Key signingKey;

    /**
     * 初始化签名密钥
     */
    @PostConstruct
    public void init() {
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成访问令牌
     *
     * @param userId   用户ID
     * @param tenantId 租户ID
     * @param username 用户名
     * @return 访问令牌
     */
    public String generateToken(Long userId, Long tenantId, String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("tenantId", tenantId);
        claims.put("username", username);
        return createToken(claims, username, expiration);
    }

    /**
     * 生成刷新令牌
     *
     * @param userId   用户ID
     * @param tenantId 租户ID
     * @param username 用户名
     * @return 刷新令牌
     */
    public String generateRefreshToken(Long userId, Long tenantId, String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("tenantId", tenantId);
        claims.put("username", username);
        claims.put("type", "refresh");
        return createToken(claims, username, refreshExpiration);
    }

    /**
     * 创建令牌
     *
     * @param claims     声明信息
     * @param subject    主题
     * @param expiration 过期时间
     * @return 令牌字符串
     */
    private String createToken(Map<String, Object> claims, String subject, Long expiration) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(signingKey, SignatureAlgorithm.HS512)
                .compact();
    }

    /**
     * 解析令牌
     *
     * @param token 令牌字符串
     * @return 声明信息
     */
    public Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(signingKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 验证令牌
     *
     * @param token 令牌字符串
     * @return 是否有效
     */
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (Exception e) {
            log.error("令牌验证失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 获取用户ID
     *
     * @param token 令牌字符串
     * @return 用户ID
     */
    public Long getUserId(String token) {
        Claims claims = parseToken(token);
        return claims.get("userId", Long.class);
    }

    /**
     * 获取租户ID
     *
     * @param token 令牌字符串
     * @return 租户ID
     */
    public Long getTenantId(String token) {
        Claims claims = parseToken(token);
        return claims.get("tenantId", Long.class);
    }

    /**
     * 获取用户名
     *
     * @param token 令牌字符串
     * @return 用户名
     */
    public String getUsername(String token) {
        Claims claims = parseToken(token);
        return claims.getSubject();
    }

    /**
     * 获取令牌过期时间
     *
     * @param token 令牌字符串
     * @return 过期时间
     */
    public Date getExpiration(String token) {
        Claims claims = parseToken(token);
        return claims.getExpiration();
    }

    /**
     * 判断令牌是否过期
     *
     * @param token 令牌字符串
     * @return 是否过期
     */
    public boolean isTokenExpired(String token) {
        try {
            Date expiration = getExpiration(token);
            return expiration.before(new Date());
        } catch (Exception e) {
            return true;
        }
    }

    /**
     * 获取令牌前缀
     *
     * @return 令牌前缀
     */
    public String getTokenPrefix() {
        return tokenPrefix;
    }

    /**
     * 获取令牌头名称
     *
     * @return 令牌头名称
     */
    public String getHeaderName() {
        return headerName;
    }
}

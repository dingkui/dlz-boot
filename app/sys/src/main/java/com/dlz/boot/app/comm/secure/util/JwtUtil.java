package com.dlz.boot.app.comm.secure.util;

import com.dlz.boot.app.comm.secure.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

import java.nio.charset.StandardCharsets;

/**
 * Jwt工具类
 *
 * @author dk
 */
public class JwtUtil {

    /**
     * token基础配置
     */
    public static final String BEARER = "bearer";
    public static final int AUTH_LENGTH = 7;

    /**
     * 当前应用的 JWT 签名密钥
     */
    private final javax.crypto.SecretKey signingKey;

    public JwtUtil(JwtProperties properties) {
        String key = properties.getSignKey();
        if (key == null || key.isBlank() || key.getBytes(StandardCharsets.UTF_8).length
                < com.dlz.boot.app.comm.secure.constant.JwtConstant.SECRET_KEY_LENGTH) {
            throw new IllegalStateException("dlz.boot.jwt.sign-key must contain at least 32 bytes");
        }
        this.signingKey = new javax.crypto.spec.SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    javax.crypto.SecretKey signingKey() {
        return signingKey;
    }

    public static String getToken(String auth) {
        return auth != null && auth.regionMatches(true, 0, "Bearer ", 0, AUTH_LENGTH)
                ? auth.substring(AUTH_LENGTH) : auth;
    }

    public Claims parseJWT(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        try {
            return Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token).getPayload();
        } catch (io.jsonwebtoken.JwtException | IllegalArgumentException invalid) {
            return null;
        }
    }
}

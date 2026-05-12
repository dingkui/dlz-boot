package com.dlz.boot.app.comm.secure.util;

import com.dlz.boot.app.comm.secure.config.JwtProperties;
import com.dlz.kit.cache.CacheUtil;
import com.dlz.kit.consts.Charsets;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.util.StringUtils;

import java.util.Base64;

/**
 * Jwt工具类
 *
 * @author dk
 */
public class JwtUtil {

	/**
	 * token基础配置
	 */
	public static String BEARER = "bearer";
	public static Integer AUTH_LENGTH = 7;

	/**
	 * token保存至redis的key
	 */
	private static final String REFRESH_TOKEN_CACHE = "dlz:refreshToken";
	private static final String TOKEN_CACHE = "dlz:token";
	private static final String TOKEN_KEY = "token:state:";

	/**
	 * jwt配置
	 */
	private static JwtProperties jwtProperties;


	public static JwtProperties getJwtProperties() {
		return jwtProperties;
	}

	public static void setJwtProperties(JwtProperties properties) {
		if (JwtUtil.jwtProperties == null) {
			JwtUtil.jwtProperties = properties;
		}
	}

	/**
	 * 签名加密
	 */
	public static String getBase64Security() {
		return Base64.getEncoder().encodeToString(getJwtProperties().getSignKey().getBytes(Charsets.UTF_8));
	}

	/**
	 * 获取请求传递的token串
	 *
	 * @param auth token
	 * @return String
	 */
	public static String getToken(String auth) {
		if ((auth != null) && (auth.length() > AUTH_LENGTH)) {
			String headStr = auth.substring(0, 6).toLowerCase();
			if (headStr.compareTo(BEARER) == 0) {
				auth = auth.substring(7);
			}
			return auth;
		}
		return null;
	}

	/**
	 * 解析jsonWebToken
	 *
	 * @param jsonWebToken token串
	 * @return Claims
	 */
	public static Claims parseJWT(String jsonWebToken) {
		if(StringUtils.isEmpty(jsonWebToken)){
			return null;
		}
		try {
			return Jwts.parserBuilder()
				.setSigningKey(Base64.getDecoder().decode(getBase64Security())).build()
				.parseClaimsJws(jsonWebToken).getBody();
		} catch (Exception ex) {
			return null;
		}
	}

	/**
	 * 获取保存在redis的accessToken
	 *    租户id
	 * @param userId      用户id
	 * @param accessToken accessToken
	 * @return accessToken
	 */
	public static String getAccessToken(String userId, String accessToken) {
		return String.valueOf(CacheUtil.get(TOKEN_CACHE,getAccessTokenKey(userId, accessToken)));
	}


	/**
	 * 添加accessToken至redis
	 *    租户id
	 * @param userId      用户id
	 * @param accessToken accessToken
	 * @param expire      过期时间
	 */
	public static void addAccessToken(String userId, String accessToken, int expire) {
		CacheUtil.evict(TOKEN_CACHE, getAccessTokenKey(userId, accessToken));
		CacheUtil.put(TOKEN_CACHE, getAccessTokenKey(userId, accessToken),accessToken,expire);
	}

	/**
	 * 删除保存在redis的accessToken
	 * 租户id
	 * @param userId   用户id
	 */
	public static void removeAccessToken(String userId) {
		removeAccessToken(userId, null);
	}

	/**
	 * 删除保存在redis的accessToken
	 *    租户id
	 * @param userId      用户id
	 * @param accessToken accessToken
	 */
	public static void removeAccessToken(String userId, String accessToken) {
		CacheUtil.evict(TOKEN_CACHE, getAccessTokenKey(userId, accessToken));
	}

	/**
	 * 获取accessToken索引
	 *    租户id
	 * @param userId      用户id
	 * @param accessToken accessToken
	 * @return token索引
	 */
	public static String getAccessTokenKey(String userId, String accessToken) {
		String key = TOKEN_KEY;
		if (getJwtProperties().getSingle() || StringUtils.isEmpty(accessToken)) {
			return key.concat(userId);
		} else {
			return key.concat(accessToken);
		}
	}

	/**
	 * 获取保存在redis的refreshToken
	 *     租户id
	 * @param userId       用户id
	 * @param refreshToken refreshToken
	 * @return accessToken
	 */
	public static String getRefreshToken(String userId, String refreshToken) {
		return String.valueOf(CacheUtil.get(REFRESH_TOKEN_CACHE, getRefreshTokenKey(userId)));
	}

	/**
	 * 添加refreshToken至redis
	 *     租户id
	 * @param userId       用户id
	 * @param refreshToken refreshToken
	 * @param expire       过期时间
	 */
	public static void addRefreshToken(String userId, String refreshToken, int expire) {
		CacheUtil.evict(REFRESH_TOKEN_CACHE, getRefreshTokenKey(userId));
		CacheUtil.put(REFRESH_TOKEN_CACHE, getRefreshTokenKey(userId), refreshToken, expire);
	}

	/**
	 * 删除保存在refreshToken的token
	 * 租户id
	 * @param userId   用户id
	 */
	public static void removeRefreshToken(String userId) {
		CacheUtil.evict(REFRESH_TOKEN_CACHE, getRefreshTokenKey(userId));
	}

	/**
	 * 获取refreshToken索引
	 * 租户id
	 * @param userId   用户id
	 * @return token索引
	 */
	public static String getRefreshTokenKey(String userId) {
		return TOKEN_KEY.concat(userId);
	}

}

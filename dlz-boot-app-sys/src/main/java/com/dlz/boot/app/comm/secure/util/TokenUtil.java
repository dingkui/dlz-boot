package com.dlz.boot.app.comm.secure.util;

import com.dlz.boot.app.comm.secure.model.TokenInfo;
import com.dlz.boot.base.auth.model.TokenUser;
import com.dlz.boot.base.util.net.WebUtil;
import com.dlz.kit.util.ValUtil;
import com.dlz.kit.util.system.FieldReflections;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 认证工具类
 *
 * @author dk
 */
@Slf4j
public class TokenUtil {
	public final static String CAPTCHA_HEADER_KEY = "Captcha-Key";
	public final static String CAPTCHA_HEADER_CODE = "Captcha-Code";
	public final static String USER_TYPE_HEADER_KEY = "User-Type";
    public final static String ACCESS_TOKEN = "access_token";
    public final static String REFRESH_TOKEN = "refresh_token";
    public final static String HEADER = "jwt-auth";
    public final static String BEARER = "bearer";
    public final static String TOKEN_TYPE = "token_type";
    public final static String EXPIRES_IN = "expires_in";
    public final static String USER_ID = "user_id";
    public final static String DEPT_ID = "dept_id";
    public final static String CLIENT_ID = "client_id";
	/**
	 * 创建认证token
	 * @return token
	 */
	public static TokenUser getUserFromAccessToken(String token) {
		token = JwtUtil.getToken(token);
		final Claims claims = JwtUtil.parseJWT(token);
		if (claims == null) {
			return null;
		}
		String tokenType = ValUtil.toStr(claims.get(TOKEN_TYPE));
		if (tokenType.equals(ACCESS_TOKEN)) {
			final List<Field> fields = FieldReflections.getFields(TokenUser.class);
			TokenUser tokenUser = new TokenUser();
			fields.forEach(field -> {
				final Object o = claims.get(field.getName());
				if(o!=null){
					FieldReflections.setValue(tokenUser, field, o);
				}
			});
			return tokenUser;
		}
		return null;
	}

	/**
	 * 创建认证token
	 *
	 * @param user TokenUser
	 * @return token
	 */
	public static TokenInfo createAccessToken(TokenUser user) {
		//设置jwt参数
		Map<String, Object> param = new HashMap<>(16);
		param.put(TOKEN_TYPE, ACCESS_TOKEN);
		final List<Field> fields = FieldReflections.getFields(TokenUser.class);
		fields.forEach(field -> {
			final Object o = FieldReflections.getValue(user, field);
			if(o!=null){
				param.put(field.getName(),  o);
			}
		});
		//拼装accessToken
		final TokenInfo jwt = SecureUtil.createJWT(param, "audience", "issuser", ACCESS_TOKEN);
		WebUtil.setCookie(HEADER,jwt.getToken(),"/", SecureUtil.getAccessTokenValidity());
		return jwt;
	}

	/**
	 * 创建refreshToken
	 *
	 * @param userId
	 * @return refreshToken
	 */
	public static TokenInfo createRefreshToken(Long userId) {
		Map<String, Object> param = new HashMap<>(16);
		param.put(TOKEN_TYPE, REFRESH_TOKEN);
		param.put(USER_ID, userId);
		return SecureUtil.createJWT(param, "audience", "issuser", REFRESH_TOKEN);
	}
	/**
	 * refreshToken中取得userId
	 * @return UserId
	 */
	public static Long getUserIdFromRefreshToken(String token) {
		final Claims claims = JwtUtil.parseJWT(token);
		if(claims == null){
			return null;
		}
		String tokenType = ValUtil.toStr(claims.get(TOKEN_TYPE));
		if (tokenType.equals(REFRESH_TOKEN)) {
			return ValUtil.toLong(claims.get(USER_ID));
		}
		return null;
	}
}

package com.dlz.boot.app.sys.auth.utils;

import com.dlz.boot.app.sys.auth.constant.TokenConstant;
import com.dlz.boot.comm.utils.WebUtil;
import com.dlz.boot.core.jwt.JwtUtil;
import com.dlz.boot.core.jwt.config.JwtProperties;
import com.dlz.boot.core.secure.TokenInfo;
import com.dlz.boot.core.secure.TokenUser;
import com.dlz.boot.core.secure.utils.SecureUtil;
import com.dlz.comm.util.ValUtil;
import com.dlz.comm.util.system.FieldReflections;
import com.dlz.framework.holder.SpringHolder;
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
		String tokenType = ValUtil.toStr(claims.get(TokenConstant.TOKEN_TYPE));
		if (tokenType.equals(TokenConstant.ACCESS_TOKEN)) {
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
		param.put(TokenConstant.TOKEN_TYPE, TokenConstant.ACCESS_TOKEN);
		final List<Field> fields = FieldReflections.getFields(TokenUser.class);
		fields.forEach(field -> {
			final Object o = FieldReflections.getValue(user, field);
			if(o!=null){
				param.put(field.getName(),  o);
			}
		});
		//拼装accessToken
		final TokenInfo jwt = SecureUtil.createJWT(param, "audience", "issuser", TokenConstant.ACCESS_TOKEN);
		WebUtil.setCookie(TokenConstant.HEADER,jwt.getToken(),"/", SecureUtil.getAccessTokenValidity());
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
		param.put(TokenConstant.TOKEN_TYPE, TokenConstant.REFRESH_TOKEN);
		param.put(TokenConstant.USER_ID, userId);
		return SecureUtil.createJWT(param, "audience", "issuser", TokenConstant.REFRESH_TOKEN);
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
		String tokenType = ValUtil.toStr(claims.get(TokenConstant.TOKEN_TYPE));
		if (tokenType.equals(TokenConstant.REFRESH_TOKEN)) {
			return ValUtil.toLong(claims.get(TokenConstant.USER_ID));
		}
		return null;
	}
}

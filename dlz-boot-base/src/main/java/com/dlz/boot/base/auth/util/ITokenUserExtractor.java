package com.dlz.boot.base.auth.util;

import com.dlz.boot.base.auth.model.TokenUser;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Auth工具类
 *
 * @author dk
 */
public interface ITokenUserExtractor {

	/**
	 *  获取用户信息（不一定登录）
	 *
	 * @param request request
	 * @return Claims
	 */
	TokenUser getUser(HttpServletRequest request);
}

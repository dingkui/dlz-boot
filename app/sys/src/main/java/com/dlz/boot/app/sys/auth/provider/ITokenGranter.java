package com.dlz.boot.app.sys.auth.provider;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 授权认证统一接口.
 *
 * @author dk
 */
public interface ITokenGranter {

	/**
	 * 获取用户信息
	 *
	 * @param request 授权参数
	 * @return UserInfo
	 */
	Long grant(HttpServletRequest request);

}

package com.dlz.boot.app.sys.auth.constant;

/**
 * Token配置常量.
 *
 * @author dk
 */
public interface TokenConstant {
	String HEADER = "jwt-auth";
	String BEARER = "bearer";
	String ACCESS_TOKEN = "access_token";
	String REFRESH_TOKEN = "refresh_token";
	String TOKEN_TYPE = "token_type";
	String EXPIRES_IN = "expires_in";
	String USER_ID = "user_id";
	String DEPT_ID = "dept_id";
	String CLIENT_ID = "client_id";
}

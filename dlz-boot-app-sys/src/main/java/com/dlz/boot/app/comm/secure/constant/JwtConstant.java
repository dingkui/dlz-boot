package com.dlz.boot.app.comm.secure.constant;

/**
 * Jwt常量
 *
 * @author dk
 */
public interface JwtConstant {

	/**
	 * 默认key
	 */
	String DEFAULT_SECRET_KEY = "IGqXewSj7oEgbURj8Y12ygsP4TzkUfbqyrwMvVCXka4fMKSwPQScs1tEKnmmUheo4CbOkxQXtbfzWZE2JuaX";

	/**
	 * key安全长度，具体见：https://tools.ietf.org/html/rfc7518#section-3.2
	 */
	int SECRET_KEY_LENGTH = 32;

}

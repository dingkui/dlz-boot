package com.dlz.boot.app.comm.secure.model;

import lombok.Data;

/**
 * TokenInfo
 *
 * @author dk
 */
@Data
public class TokenInfo {

	/**
	 * 令牌值
	 */
	private String token;

	/**
	 * 过期秒数
	 */
	private int expire;

}

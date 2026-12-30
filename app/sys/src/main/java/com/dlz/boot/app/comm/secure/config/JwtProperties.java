package com.dlz.boot.app.comm.secure.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * JWT配置
 *
 * @author dk
 */
@Data
@ConfigurationProperties("dlz.boot.jwt")
public class JwtProperties {

	/**
	 * token是否有状态
	 */
	private Boolean state = Boolean.FALSE;

	/**
	 * 客户端token过期时间(秒)，默认一周
	 */
	private Integer accessTokenValidity=604800;

	/**
	 * 是否只可同时在线一人
	 */
	private Boolean single = Boolean.FALSE;

	/**
	 * token签名
	 */
	private String signKey;
}

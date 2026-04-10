package com.dlz.boot.core.log.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 日志配置
 *
 * @author dk
 */
@Getter
@Setter
@ConfigurationProperties("dlz.boot.log")
public class DlzLogProperties {
	/**
	 * request日志级别，默认：OFF
	 */
	private LogLevenEnum root = LogLevenEnum.WARN;
	/**
	 * dlz framework日志级别，默认：WARN
	 */
	private LogLevenEnum fw = LogLevenEnum.WARN;
	/**
	 * app 日志级别，默认：WARN
	 */
	private LogLevenEnum app = LogLevenEnum.WARN;
	/**
	 * sql 日志级别，默认：INFO
	 */
	private LogLevenEnum sql = LogLevenEnum.INFO;

	/**
	 * 是否开启异常日志推送
	 */
	private Boolean errorLog = true;

	/**
	 * 是否开启API日志推送
	 */
	private Boolean apiLog = true;
}

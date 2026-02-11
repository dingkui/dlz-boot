package com.dlz.boot.app.sys.auth.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Arrays;
import java.util.List;

/**
 * 系统模块参数配置
 *
 * @author dk
 */
@Getter
@Setter
@ConfigurationProperties("dlz.boot.app.sys")
public class DlzAppSysProperties {
	/**
	 * 支持的渠道 ma 后台管理 api 前端api
	 */
	private List<String> applyChannel=Arrays.asList("ma");
	/**
	 * 登录图形验证码长度，为0时不验证
	 */
	private int authCaptchaLength=5;
	/**
	 * 登录图形验证码取值范围 1-6
	 */
	private int authCaptchaType=1;
}

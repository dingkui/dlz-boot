package com.dlz.boot.app.comm.secure.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * 客户端校验配置
 *
 * @author dk
 */
@Data
@ConfigurationProperties("dlz.boot.secure")
public class DlzSecureProperties {
	/**
	 * 鉴权放行请求
	 */
	private final List<String> skipUrl = new ArrayList<>();
}

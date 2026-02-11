package com.dlz.boot.app.comm.filter.request;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * Request配置类
 *
 * @author dk
 */
@Data
@ConfigurationProperties("dlz.boot.request")
public class RequestProperties {

	/**
	 * 开启自定义request
	 */
	private Boolean enabled = false;

	/**
	 * 放行url
	 */
	private List<String> skipUrl = new ArrayList<>();

}

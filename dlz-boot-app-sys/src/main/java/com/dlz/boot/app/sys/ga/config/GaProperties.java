package com.dlz.boot.app.sys.ga.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * DlzFileProperties
 *
 * @author dk
 */
@Getter
@Setter
@ConfigurationProperties("dlz.boot.ga")
public class GaProperties {
	/**
	 * 代理的目标地址
	 */
	private String host="";
	/**
	 * 允许访问的域名
	 */
	private List<String> applySites= new ArrayList<>();
	/**
	 * 是否开启ga
	 */
	private boolean enable = false;

	/**
	 * 非法请求校验，校验请求来源
	 * @param referer
	 * @return
	 */
	public boolean checkReferer(String referer) {
		//1.非法请求校验，校验请求来源
		if (applySites.isEmpty()) {
			return true;
		}
		for (int i = 0; i < applySites.size(); i++) {
			if (referer.indexOf(applySites.get(i)) != -1) {
				return true;
			}
		}
		return false;
	}
}

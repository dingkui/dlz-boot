package com.dlz.boot.base.util.net;

import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;

/**
 * url处理工具类
 *
 * @author dk
 */
public class UrlUtil extends org.springframework.web.util.UriUtils {

	/**
	 * url 编码
	 *
	 * @param source source
	 * @return sourced String
	 */
	public static String encode(String source) {
		return encode(source, StandardCharsets.UTF_8);
	}

	/**
	 * url 解码
	 *
	 * @param source source
	 * @return decoded String
	 */
	public static String decode(String source) {
		return decode(source, StandardCharsets.UTF_8);
	}

	/**
	 * 获取url路径
	 *
	 * @param uriStr 路径
	 * @return url路径
	 */
	public static String getPath(String uriStr) {
		URI uri;

		try {
			uri = new URI(uriStr);
		} catch (URISyntaxException var3) {
			throw new RuntimeException(var3);
		}

		return uri.getPath();
	}

}

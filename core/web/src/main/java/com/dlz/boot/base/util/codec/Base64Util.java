package com.dlz.boot.base.util.codec;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Base64工具
 *
 * @author dk
 */
public class Base64Util {

	// 保持历史方法签名，标准编码交给 Kit 6.8，URL 形式沿用无填充格式。
	public static byte[] encode(byte[] value) {
		return com.dlz.kit.util.encry.Base64.encode(value);
	}

	public static byte[] decode(byte[] value) {
		return com.dlz.kit.util.encry.Base64.decode(value);
	}

	public static String encodeToString(byte[] value) {
		return com.dlz.kit.util.encry.Base64.encode2Str(value);
	}

	public static byte[] decodeFromString(String value) {
		return com.dlz.kit.util.encry.Base64.decode(value);
	}

	public static byte[] encodeUrlSafe(byte[] value) {
		return Base64.getUrlEncoder().withoutPadding().encode(value);
	}

	public static byte[] decodeUrlSafe(byte[] value) {
		return Base64.getUrlDecoder().decode(value);
	}

	public static String encodeToUrlSafeString(byte[] value) {
		return Base64.getUrlEncoder().withoutPadding().encodeToString(value);
	}

	public static byte[] decodeFromUrlSafeString(String value) {
		return Base64.getUrlDecoder().decode(value);
	}

	/**
	 * 编码
	 *
	 * @param value 字符串
	 * @return {String}
	 */
	public static String encode(String value) {
		return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
	}

	/**
	 * 编码
	 *
	 * @param value   字符串
	 * @param charset 字符集
	 * @return {String}
	 */
	public static String encode(String value, java.nio.charset.Charset charset) {
		byte[] val = value.getBytes(charset);
		return new String(Base64Util.encode(val), charset);
	}

	/**
	 * 编码URL安全
	 *
	 * @param value 字符串
	 * @return {String}
	 */
	public static String encodeUrlSafe(String value) {
		return Base64Util.encodeUrlSafe(value, StandardCharsets.UTF_8);
	}

	/**
	 * 编码URL安全
	 *
	 * @param value   字符串
	 * @param charset 字符集
	 * @return {String}
	 */
	public static String encodeUrlSafe(String value, java.nio.charset.Charset charset) {
		byte[] val = value.getBytes(charset);
		return new String(Base64Util.encodeUrlSafe(val), charset);
	}

	/**
	 * 解码
	 *
	 * @param value 字符串
	 * @return {String}
	 */
	public static String decode(String value) {
		return Base64Util.decode(value, StandardCharsets.UTF_8);
	}

	/**
	 * 解码
	 *
	 * @param value   字符串
	 * @param charset 字符集
	 * @return {String}
	 */
	public static String decode(String value, java.nio.charset.Charset charset) {
		byte[] val = value.getBytes(charset);
		byte[] decodedValue = Base64Util.decode(val);
		return new String(decodedValue, charset);
	}

	/**
	 * 解码URL安全
	 *
	 * @param value 字符串
	 * @return {String}
	 */
	public static String decodeUrlSafe(String value) {
		return Base64Util.decodeUrlSafe(value, StandardCharsets.UTF_8);
	}

	/**
	 * 解码URL安全
	 *
	 * @param value   字符串
	 * @param charset 字符集
	 * @return {String}
	 */
	public static String decodeUrlSafe(String value, java.nio.charset.Charset charset) {
		byte[] val = value.getBytes(charset);
		byte[] decodedValue = Base64Util.decodeUrlSafe(val);
		return new String(decodedValue, charset);
	}
}

package com.dlz.boot.base.validation.impl;

import com.dlz.boot.base.util.text.StringUtil;
import com.dlz.boot.base.validation.IValidator;

/**
 * 正则表达式校验
 *
 * @author dk
 * @date 2022/4/20
 */
public class RequestValidator implements IValidator<String> {
	private final String msg="不能为空";
	@Override
	public boolean isValid(String value, Object... paras) {
		return !StringUtil.isBlank(value);
	}

	@Override
	public String getMessage(Object... paras) {
		return String.format(msg,paras);
	}
}

package com.dlz.boot.app.comm.validate.impl;

import com.dlz.boot.app.comm.validate.IValidator;
import com.dlz.boot.comm.utils.StringUtil;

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

package com.dlz.boot.app.comm.validate.impl;

import com.dlz.boot.app.comm.validate.IValidator;
import com.dlz.boot.app.comm.validate.IdCardCheckUtil;

/**
 * 身份证号校验
 *
 * @author dk
 */
public class IdCardValidator implements IValidator<String> {
	private final String msg="有误";
	@Override
	public boolean isValid(String value, Object... paras) {
		return IdCardCheckUtil.check(value);
	}

	@Override
	public String getMessage(Object... paras) {
		return String.format(msg);
	}
}

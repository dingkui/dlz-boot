package com.dlz.boot.app.comm.validate.impl;

import com.dlz.boot.app.comm.validate.IValidator;

/**
 * 正则表达式校验
 *
 * @author dk
 * @date 2022/4/20
 */
public class MinLengthValidator implements IValidator<String> {
	private final String msg="的最小长度为%d";
	@Override
	public boolean isValid(String value, Object... paras) {
		if(value==null){
			value = "";
		}
		return value.length()>=(Integer)paras[0];
	}

	@Override
	public String getMessage(Object... paras) {
		return String.format(msg,paras);
	}
}

package com.dlz.boot.base.validation.impl;

import com.dlz.boot.base.validation.IValidator;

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

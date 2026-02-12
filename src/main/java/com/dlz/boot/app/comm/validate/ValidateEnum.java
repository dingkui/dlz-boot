package com.dlz.boot.app.comm.validate;

import com.dlz.boot.app.comm.validate.impl.*;
import com.dlz.boot.app.comm.validate.impl.IdCardValidator;
import com.dlz.comm.exception.ValidateException;

/**
 * 校验枚举
 * @author dk
 * @date 2022/4/14 15:39
 */
public enum ValidateEnum {
	idCard(new IdCardValidator()),
	phone(new RegexValidator("^1[3-9]\\d{9}$|^\\+\\d{13}")),
	regex(new RegexValidator()),
	re(new RequestValidator()),
	maxLen(new MaxLengthValidator()),
	minLen(new MinLengthValidator());

	/**
	 * 状态名称
	 */
	private IValidator validator;

	ValidateEnum(IValidator validator) {
		this.validator = validator;
	}

	public boolean validate(Object obj){
		return validator.isValid(obj);
	}


	public void validate(Object obj,String name,Object ... paras){
		if(!validator.isValid(obj,paras)){
			throw new ValidateException(name+validator.getMessage(paras));
		}
	}
}

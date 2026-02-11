package com.dlz.boot.app.comm.validate;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

/**
 * 身份证号校验
 */
public class IdCardValidator implements ConstraintValidator<IdCard, String> {
	@Override
	public boolean isValid(String value, ConstraintValidatorContext context) {
		return IdCardCheckUtil.check(value);
	}
}

package com.dlz.boot.base.validation;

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

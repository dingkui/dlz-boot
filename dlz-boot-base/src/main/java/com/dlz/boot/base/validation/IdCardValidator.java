package com.dlz.boot.base.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * 身份证号校验
 */
public class IdCardValidator implements ConstraintValidator<IdCard, String> {
	@Override
	public boolean isValid(String value, ConstraintValidatorContext context) {
		return IdCardCheckUtil.check(value);
	}
}

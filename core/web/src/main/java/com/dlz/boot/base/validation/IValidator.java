package com.dlz.boot.base.validation;

/**
 * 身份证号校验
 *
 * @author dk
 */
public interface IValidator<T>  {
	boolean isValid(T value, Object... paras);
	String getMessage(Object... paras);
}

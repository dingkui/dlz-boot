package com.dlz.boot.base.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

/**
 * 整数类型验证器注解（验证整数的枚举值）
 * @author dk
 */
@Target( {ElementType.PARAMETER, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = IdCardValidator.class)
@Documented
public @interface IdCard {
	/** 异常提示信息 */
	String message() default "身份证号有误";

	/** 默认配置 - 不加要报错 */
	Class<?>[] groups() default {};

	/** 默认配置 - 不加要报错 */
	Class<? extends Payload>[] payload() default {};
}

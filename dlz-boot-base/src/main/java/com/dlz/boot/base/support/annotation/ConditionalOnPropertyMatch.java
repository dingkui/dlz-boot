package com.dlz.boot.base.support.annotation;

import org.springframework.context.annotation.Conditional;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
@Documented
@Conditional({PropertyMatchCondition.class})
public @interface ConditionalOnPropertyMatch {
    String[] value() default {};

    String[] matchs() default {""};

    String defaultValue() default "false";
}

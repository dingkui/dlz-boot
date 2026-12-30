package com.dlz.boot.base.auth.annotation;

import java.lang.annotation.*;

/** 方法上的权限表达式优先于类上的声明。 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Inherited
@Documented
public @interface PreAuth {
    String value() default "hasAuth()";
}

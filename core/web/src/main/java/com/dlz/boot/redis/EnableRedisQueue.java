package com.dlz.boot.redis;

import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.context.annotation.Import;
import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Import(QueueProviderRegistrar.class)
@ImportAutoConfiguration(RedisQueueAutoConfiguration.class)
public @interface EnableRedisQueue {
    Class<?>[] providers() default {};
}

package com.dlz.boot.base.launch;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import java.util.Properties;

/** 兼容启动入口。环境、端口和外部配置均由应用选择。 */
public class DlzApplication {
    public static ConfigurableApplicationContext run(String appName, Class<?> source, String... args) {
        return createSpringApplicationBuilder(appName, source, args).run(args);
    }

    public static SpringApplicationBuilder createSpringApplicationBuilder(String appName, Class<?> source, String... args) {
        SpringApplicationBuilder builder = new SpringApplicationBuilder(source);
        if (appName != null && !appName.isBlank()) {
            builder.properties("spring.application.name=" + appName);
        }
        return builder;
    }

    public static void setProperty(Properties props, String key, String value) {
        props.putIfAbsent(key, value);
    }
}

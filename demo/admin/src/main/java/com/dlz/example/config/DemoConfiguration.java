package com.dlz.example.config;

import com.dlz.boot.app.sys.auth.utils.PasswordUtil;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import javax.sql.DataSource;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.Set;

/** 示例启动时创建演示用户，并只开放示例需要的系统接口。 */
@Configuration(proxyBeanMethods = false)
class DemoConfiguration {
    private static final Set<String> ENDPOINTS = Set.of(
            "/ma-auth/captcha", "/ma-auth/token", "/ma-auth/user-info", "/ma-auth/logout",
            "/ma-system/menu/routes", "/ma-system/menu/buttons", "/ma-system/menu/rights",
            "/ge/code/list");

    @Bean
    static BeanFactoryPostProcessor demoSigningKey(ConfigurableEnvironment environment) {
        return factory -> {
            byte[] key = new byte[48];
            new SecureRandom().nextBytes(key);
            environment.getPropertySources().addFirst(new MapPropertySource("demoSigningKey",
                    Map.of("dlz.boot.jwt.sign-key", Base64.getEncoder().encodeToString(key))));
        };
    }

    @Bean
    SmartInitializingSingleton demoUsers(DataSource dataSource) {
        return () -> {
            JdbcTemplate jdbc = new JdbcTemplate(dataSource);
            jdbc.update("UPDATE sys_user SET password=? WHERE account='devadmin'", PasswordUtil.hash("DemoOnly!83"));
            jdbc.update("UPDATE sys_user SET password=? WHERE account='devreader'", PasswordUtil.hash("DemoRead!83"));
        };
    }

    @Bean
    SmartInitializingSingleton demoEndpoints(
            @Qualifier("requestMappingHandlerMapping") RequestMappingHandlerMapping mappings) {
        return () -> mappings.getHandlerMethods().forEach((mapping, handler) -> {
            String name = handler.getBeanType().getPackageName();
            if (name.startsWith("com.dlz.boot.app.sys.")) {
                // The read-only code list retains its own administrator check.
                // Do not expose code generation, database configuration, or unrelated SYS operations.
                if (!ENDPOINTS.containsAll(mapping.getPatternValues())) mappings.unregisterMapping(mapping);
            }
        });
    }
}

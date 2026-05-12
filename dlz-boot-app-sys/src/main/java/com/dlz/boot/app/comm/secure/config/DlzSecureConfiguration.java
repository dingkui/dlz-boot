package com.dlz.boot.app.comm.secure.config;


import com.dlz.boot.app.comm.secure.interceptor.TokenInterceptor;
import com.dlz.boot.app.sys.auth.aspect.AuthAspect;
import com.dlz.boot.base.auth.util.ITokenUserExtractor;
import com.dlz.boot.base.constant.Const;
import lombok.AllArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.ArrayList;
import java.util.List;

/**
 * 安全配置类
 *
 * @author dk
 */
@Configuration(proxyBeanMethods = false)
@AllArgsConstructor
@EnableConfigurationProperties({DlzSecureProperties.class})
@Order(Ordered.HIGHEST_PRECEDENCE)
public class DlzSecureConfiguration implements WebMvcConfigurer {
    private final DlzSecureProperties secureProperties;

    @Override
    public void addInterceptors(@NonNull InterceptorRegistry registry) {
        /**
         * 默认放行规则
         */
        final List<String> excludePathPatterns = new ArrayList<>();

        excludePathPatterns.add("/actuator/health/**");

        excludePathPatterns.add("/v2/api-docs/**");
        excludePathPatterns.add("/v3/**");
        excludePathPatterns.add("/swagger-resources/**");
        excludePathPatterns.add("/doc.html");
        excludePathPatterns.add("/js/**");
        excludePathPatterns.add("/webjars/**");
        excludePathPatterns.add("/druid/**");
        excludePathPatterns.add("/favicon.ico");

        excludePathPatterns.add("/error/**");
        excludePathPatterns.add("/assets/**");
        excludePathPatterns.add("/s/**");
        excludePathPatterns.add("/ga/**");
        excludePathPatterns.add("/file/**");

        excludePathPatterns.add("/auth/**");
        excludePathPatterns.add("/token/**");
        excludePathPatterns.add("/log/**");
        excludePathPatterns.add("/menu/routes");
        excludePathPatterns.add("/menu/auth-routes");
        excludePathPatterns.add("/menu/top-menu");
        excludePathPatterns.add("/process/resource-view");
        excludePathPatterns.add("/process/diagram-view");
        excludePathPatterns.add("/manager/check-upload");

        excludePathPatterns.add("/" + Const.AppName.NAME_PREFIX + "auth/**");
        excludePathPatterns.add("/" + Const.AppName.SYSTEM_NAME + "/menu/routes");
        excludePathPatterns.add("/" + Const.AppName.SYSTEM_NAME + "/menu/auth-routes");
        excludePathPatterns.add("/" + Const.AppName.SYSTEM_NAME + "/menu/top-menu");

        // 设置路径放行
        registry.addInterceptor(new TokenInterceptor())
                .excludePathPatterns(excludePathPatterns)
                .excludePathPatterns(secureProperties.getSkipUrl());

    }

    @Bean
    public AuthAspect authAspect() {
        return new AuthAspect();
    }

    @Bean
    public ITokenUserExtractor tokenUserExtractor() {
        return new JwtTokenUserExtractor();
    }

}

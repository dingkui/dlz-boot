package com.dlz.boot.core.secure.config;


import com.dlz.boot.app.sys.auth.aspect.AuthAspect;
import com.dlz.boot.core.secure.interceptor.TokenInterceptor;
import com.dlz.boot.core.secure.props.DlzSecureProperties;
import com.dlz.boot.core.secure.registry.SecureRegistry;
import lombok.AllArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 安全配置类
 *
 * @author dk
 */
@Order
@Configuration(proxyBeanMethods = false)
@AllArgsConstructor
@EnableConfigurationProperties({DlzSecureProperties.class})
public class SecureConfiguration implements WebMvcConfigurer {

    private final SecureRegistry secureRegistry;

    private final DlzSecureProperties secureProperties;

    @Override
    public void addInterceptors(@NonNull InterceptorRegistry registry) {
        // 设置路径放行
        registry.addInterceptor(new TokenInterceptor())
                .excludePathPatterns(secureRegistry.getExcludePatterns())
                .excludePathPatterns(secureRegistry.getDefaultExcludePatterns())
                .excludePathPatterns(secureProperties.getSkipUrl());

    }

    @Bean
    public AuthAspect authAspect() {
        return new AuthAspect();
    }

}

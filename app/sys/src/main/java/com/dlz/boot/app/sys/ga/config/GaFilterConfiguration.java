package com.dlz.boot.app.sys.ga.config;

import com.dlz.boot.app.sys.ga.Ga;
import com.dlz.boot.app.sys.ga.http.GaForwarder;
import com.dlz.boot.app.sys.ga.http.GaHttpExecutor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * GaFileFilter 注册配置
 * 仅在 dlz.boot.ga.enable=true 时生效，且仅拦截 /file/* 路径
 *
 * @author dk
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(value = "dlz.boot.ga.enable", havingValue = "true")
public class GaFilterConfiguration {

    @Bean
    public Ga ga() {
        return new Ga(new GaForwarder(new GaHttpExecutor()));
    }

    @Bean
    public FilterRegistrationBean<GaFileFilter> gaFileFilterRegistration(Ga ga) {
        FilterRegistrationBean<GaFileFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new GaFileFilter(ga));
        registration.addUrlPatterns("/file/*");
        registration.setName("gaFileFilter");
        registration.setOrder(1);
        return registration;
    }
}

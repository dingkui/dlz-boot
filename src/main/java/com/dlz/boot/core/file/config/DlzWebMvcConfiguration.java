package com.dlz.boot.core.file.config;

import com.dlz.boot.app.comm.support.resolver.TokenArgumentResolver;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * WEB配置
 *
 * @author dk
 */
@Slf4j
@Configuration(proxyBeanMethods = false)
@Order(Ordered.HIGHEST_PRECEDENCE)
@AllArgsConstructor
@EnableConfigurationProperties({DlzFileProperties.class})
public class DlzWebMvcConfiguration implements WebMvcConfigurer {
    private final DlzFileProperties dlzFileProperties;
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String path = dlzFileProperties.getResourceRoot();
        registry.addResourceHandler(new String[]{"file/**","upload/**"}).addResourceLocations(new String[]{"file:" + path + "/upload/"});
        dlzFileProperties.getResources().forEach(item->{
            String[] s = item.split(" ");
            List<String> collect = Arrays.stream(s).collect(Collectors.toList());
            collect.remove(0);
            String[] objects = collect.toArray(new String[collect.size()]);
            registry.addResourceHandler(s[0]).addResourceLocations(objects);
        });
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> argumentResolvers) {
        argumentResolvers.add(new TokenArgumentResolver());
    }

}

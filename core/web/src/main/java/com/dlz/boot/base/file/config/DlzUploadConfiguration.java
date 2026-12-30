package com.dlz.boot.base.file.config;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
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
@org.springframework.boot.autoconfigure.AutoConfiguration
@org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication(type = org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication.Type.SERVLET)
@Order(Ordered.HIGHEST_PRECEDENCE)
@AllArgsConstructor
@EnableConfigurationProperties({DlzFileProperties.class})
public class DlzUploadConfiguration implements WebMvcConfigurer {
    private final DlzFileProperties dlzFileProperties;
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String path = dlzFileProperties.getResourceRoot();
        registry.addResourceHandler("file/**","upload/**").addResourceLocations("file:" + path + "/upload/");
        dlzFileProperties.getResources().forEach(item->{
            String[] s = item.split(" ");
            List<String> collect = Arrays.stream(s).collect(Collectors.toList());
            collect.remove(0);
            String[] objects = collect.toArray(new String[collect.size()]);
            registry.addResourceHandler(s[0]).addResourceLocations(objects);
        });
    }
}

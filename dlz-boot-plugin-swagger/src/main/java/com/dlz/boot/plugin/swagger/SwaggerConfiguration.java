package com.dlz.boot.plugin.swagger;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.atomic.AtomicInteger;

@Configuration
@ConditionalOnProperty(value = "dlz.boot.swagger.enable", havingValue = "true")
@EnableConfigurationProperties(SwaggerProperties.class)
@Slf4j
@AllArgsConstructor
public class SwaggerConfiguration {
    private final SwaggerProperties swaggerProperties;
    private final ConfigurableListableBeanFactory beanFactory;

    /**
     * 系统模块
     */
    @Bean
    public GroupedOpenApi sysApi() {
        AtomicInteger i = new AtomicInteger(1);
        swaggerProperties.getDockers().forEach(s -> {
            String[] arr = s.split(" ");
            String pack = arr[0];
            String name = arr[1];

            String beanName = "groupedOpenApi" + i.getAndIncrement();
            beanFactory.registerSingleton(beanName, buildGroup(name,pack));

            log.info("OpenAPI group registered: {} -> {}", name, pack);
        });
        return buildGroup(
                "系统模块",
                "com.dlz.boot.app.sys"
        );
    }

    private GroupedOpenApi buildGroup(String groupName, String... basePackages) {
        return GroupedOpenApi.builder()
                .group(groupName)
                .packagesToScan(basePackages)
                .build();
    }

    /**
     * OpenAPI 基础信息（等价 ApiInfo）
     */
    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title(swaggerProperties.getTitle())
                        .description(swaggerProperties.getDescription())
                        .version(swaggerProperties.getVersion())
                        .termsOfService(swaggerProperties.getTermsOfServiceUrl())
                        .license(new License()
                                .name(swaggerProperties.getLicense())
                                .url(swaggerProperties.getLicenseUrl()))
                        .contact(new io.swagger.v3.oas.models.info.Contact()
                                .name(swaggerProperties.getContact().getName())
                                .url(swaggerProperties.getContact().getUrl())
                                .email(swaggerProperties.getContact().getEmail())
                        )
                );
    }
}
package com.dlz.boot.app.sys.ge.code;

import com.dlz.boot.base.auth.aspect.AuthAspect;
import com.dlz.boot.base.auth.config.AuthAutoConfiguration;
import com.dlz.boot.base.config.filter.RequestProperties;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

import java.util.ArrayList;

/** 开发管理接口依赖 Base 鉴权。宿主关闭鉴权时，不注册这些接口。 */
@AutoConfiguration(after = AuthAutoConfiguration.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnBean(AuthAspect.class)
@ConditionalOnProperty(name = "dlz.boot.app.code.enabled", havingValue = "true")
@Import({CodeController.class, DatasourceController.class, TemplateController.class})
public class CodeAutoConfiguration {
    /** 此接口接收 Java 泛型和 Vue 标签，原始 JSON 直接交给管理员权限与模板校验处理。 */
    @Bean
    SmartInitializingSingleton codeTemplateRequestBody(ObjectProvider<RequestProperties> properties) {
        return () -> properties.ifAvailable(request -> {
            String path = TemplateController.PATH + "/submit";
            var skip = new ArrayList<>(request.getSkipUrl());
            if (!skip.contains(path)) skip.add(path);
            request.setSkipUrl(skip);
        });
    }
}

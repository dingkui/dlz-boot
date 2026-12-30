package com.dlz.boot.plugin.swagger;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import org.springdoc.core.customizers.GlobalOperationCustomizer;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.util.ClassUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;

import java.util.Arrays;
import java.util.List;

/** 按注解名读取旧版 Swagger 和 DLZ 权限信息，插件可以脱离 Base、SYS 单独使用。 */
final class DlzOperationCustomizer implements GlobalOperationCustomizer {
    private static final String PRE_AUTH = "com.dlz.boot.base.auth.annotation.PreAuth";
    private final String scheme;
    private final boolean defaultAuth;

    DlzOperationCustomizer(String scheme, OpenAPI api) {
        this.scheme = scheme;
        var components = api.getComponents();
        this.defaultAuth = ClassUtils.isPresent(PRE_AUTH, getClass().getClassLoader())
                && components != null && components.getSecuritySchemes() != null
                && components.getSecuritySchemes().containsKey(scheme);
    }

    @Override
    public Operation customize(Operation operation, HandlerMethod handler) {
        var method = handler.getMethod();
        var type = handler.getBeanType();
        var legacy = AnnotatedElementUtils.getMergedAnnotationAttributes(method, "io.swagger.annotations.ApiOperation");
        if (legacy != null) {
            if (!StringUtils.hasText(operation.getSummary())) operation.setSummary(legacy.getString("value"));
            if (!StringUtils.hasText(operation.getDescription()) && StringUtils.hasText(legacy.getString("notes"))) {
                operation.setDescription(legacy.getString("notes"));
            }
        }
        var group = AnnotatedElementUtils.getMergedAnnotationAttributes(type, "io.swagger.annotations.Api");
        if (group != null && !AnnotatedElementUtils.isAnnotated(type, "io.swagger.v3.oas.annotations.tags.Tag")
                && !AnnotatedElementUtils.isAnnotated(method, "io.swagger.v3.oas.annotations.Operation")) {
            List<String> tags = Arrays.stream(group.getStringArray("tags")).filter(StringUtils::hasText).toList();
            if (!tags.isEmpty()) operation.setTags(tags);
        }
        var rule = AnnotatedElementUtils.getMergedAnnotationAttributes(method, PRE_AUTH);
        if (rule == null) rule = AnnotatedElementUtils.getMergedAnnotationAttributes(type, PRE_AUTH);
        boolean anonymous = rule != null && "permitAll()".equals(rule.getString("value").trim());
        if (defaultAuth && !anonymous && operation.getSecurity() == null) {
            operation.addSecurityItem(new SecurityRequirement().addList(scheme));
        }
        return operation;
    }
}

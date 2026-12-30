package com.dlz.boot.plugin.swagger;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.GlobalOpenApiCustomizer;
import org.springdoc.core.customizers.GlobalOperationCustomizer;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

import java.util.Locale;
import java.util.Map;

@AutoConfiguration(beforeName = {
        "org.springdoc.webmvc.core.MultipleOpenApiSupportConfiguration",
        "org.springdoc.webmvc.core.configuration.MultipleOpenApiSupportConfiguration"
})
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnProperty(value = "dlz.boot.swagger.enable", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(SwaggerProperties.class)
@Import(SwaggerGroups.class)
public class SwaggerConfiguration {
    @Bean
    @ConditionalOnMissingBean(OpenAPI.class)
    public OpenAPI openAPI(SwaggerProperties config) {
        var contact = config.getContact();
        var api = new OpenAPI().info(new Info()
                .title(config.getTitle())
                .description(config.getDescription())
                .version(config.getVersion())
                .termsOfService(config.getTermsOfServiceUrl())
                .license(new License().name(config.getLicense()).url(config.getLicenseUrl()))
                .contact(new Contact().name(contact.getName()).url(contact.getUrl()).email(contact.getEmail())));
        api.addExtension("x-openapi", Map.of("x-setting", Map.of(
                "language", "zh-CN", "enableSwaggerModels", true, "enableDocumentManage", true,
                "enableRequestCache", true, "enableFooter", false)));
        var key = config.getAuthorizationApiKey();
        return api.schemaRequirement(key.getName(), new SecurityScheme()
                .type(SecurityScheme.Type.APIKEY)
                .in(SecurityScheme.In.valueOf(key.getPassAs().toUpperCase(Locale.ROOT)))
                .name(key.getKeyName())
                .description("登录后填写 bearer 空格加 infos.access_token"));
    }

    /** Knife4j 将仅有 $ref 的表单当成 JSON 编辑，展开表单顶层字段后可逐项调试。 */
    @Bean
    public GlobalOpenApiCustomizer dlzFormFields() {
        return api -> {
            if (api.getPaths() == null || api.getComponents() == null || api.getComponents().getSchemas() == null) return;
            String prefix = "#/components/schemas/";
            api.getPaths().values().forEach(path -> path.readOperations().forEach(operation -> {
                var body = operation.getRequestBody();
                if (body == null || body.getContent() == null) return;
                var form = body.getContent().get("application/x-www-form-urlencoded");
                if (form == null || form.getSchema() == null) return;
                String ref = form.getSchema().get$ref();
                if (ref == null || !ref.startsWith(prefix)) return;
                var model = api.getComponents().getSchemas().get(ref.substring(prefix.length()));
                if (model != null && model.getProperties() != null) form.setSchema(model);
            }));
        };
    }

    @Bean
    public GlobalOperationCustomizer dlzSwaggerOperations(SwaggerProperties config, OpenAPI api) {
        return new DlzOperationCustomizer(config.getAuthorizationApiKey().getName(), api);
    }
}

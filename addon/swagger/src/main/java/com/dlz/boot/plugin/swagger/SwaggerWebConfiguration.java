package com.dlz.boot.plugin.swagger;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.core.Ordered;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpHeaders;
import org.springframework.util.Assert;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** 只限制文档入口和文档数据，不关闭整个应用的静态资源映射。 */
@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@EnableConfigurationProperties(SwaggerProperties.class)
public class SwaggerWebConfiguration implements WebMvcConfigurer {
    private final SwaggerProperties config;
    private final Environment environment;

    public SwaggerWebConfiguration(SwaggerProperties config, Environment environment) {
        this.config = config;
        this.environment = environment;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        var basic = config.getBasic();
        if (!environment.containsProperty("dlz.boot.swagger.basic.enable")) {
            basic = Binder.get(environment).bind("knife4j.basic", SwaggerProperties.Basic.class).orElse(basic);
        }
        if (config.isEnable() && !basic.isEnable()) return;
        byte[] credentials = null;
        if (config.isEnable()) {
            Assert.hasText(basic.getUsername(), "Swagger Basic authentication requires a username");
            Assert.hasText(basic.getPassword(), "Swagger Basic authentication requires a password");
            credentials = HttpHeaders.encodeBasicAuth(basic.getUsername(), basic.getPassword(), StandardCharsets.UTF_8)
                    .getBytes(StandardCharsets.US_ASCII);
        }
        String docs = environment.getProperty("springdoc.api-docs.path", "/v3/api-docs");
        String ui = environment.getProperty("springdoc.swagger-ui.path", "/swagger-ui.html");
        registry.addInterceptor(new DocumentAccess(credentials))
                .addPathPatterns("/doc.html", ui, "/swagger-ui/**", "/webjars/swagger-ui/**",
                        docs, docs + "/**", docs + ".yaml", docs + ".yaml/**")
                .order(Ordered.HIGHEST_PRECEDENCE);
    }

    private record DocumentAccess(byte[] credentials) implements HandlerInterceptor {
        @Override
        public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
            if (credentials == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                return false;
            }
            String auth = request.getHeader(HttpHeaders.AUTHORIZATION);
            if (auth != null && auth.regionMatches(true, 0, "Basic ", 0, 6)
                    && MessageDigest.isEqual(credentials, auth.substring(6).getBytes(StandardCharsets.US_ASCII))) {
                return true;
            }
            response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Basic realm=\"DLZ API\", charset=\"UTF-8\"");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }
    }
}

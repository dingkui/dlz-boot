package com.dlz.boot.base.auth.config;

import com.dlz.boot.base.auth.CurrentUser;
import com.dlz.boot.base.auth.util.AuthUtil;
import com.dlz.boot.base.auth.util.ITokenUserExtractor;
import com.dlz.boot.base.auth.aspect.AuthAspect;
import com.dlz.boot.base.auth.interceptor.TokenInterceptor;
import com.dlz.boot.base.auth.SessionUserExtractor;
import com.dlz.boot.base.auth.PermissionChecker;
import com.dlz.boot.base.auth.RoleProvider;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@AutoConfiguration
@EnableAspectJAutoProxy
@org.springframework.context.annotation.Import(AuthExceptionHandler.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@EnableConfigurationProperties(DlzSecureProperties.class)
public class AuthAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean
    public com.dlz.boot.base.auth.TokenHolder tokenHolder() {
        return new com.dlz.boot.base.auth.TokenHolder();
    }

    @Bean
    @ConditionalOnMissingBean
    public ITokenUserExtractor sessionUserExtractor() {
        return new SessionUserExtractor();
    }

    @Bean
    @ConditionalOnMissingBean
    public RoleProvider sessionRoles() {
        return user -> user.getRoles() == null ? java.util.List.of() : user.getRoles();
    }

    @Bean
    @ConditionalOnMissingBean
    public PermissionChecker sessionPermissionChecker() {
        return (user, permission) -> user != null && user.getPermission() != null
                && user.getPermission().contains(permission);
    }

    @Bean
    @ConditionalOnMissingBean
    public CurrentUser currentUser(RoleProvider roles, PermissionChecker checker) {
        return new CurrentUser(AuthUtil::getUser, roles, checker);
    }

    @Bean
    public AuthAspect authAspect(RoleProvider roles, PermissionChecker checker, BeanFactory beans) {
        return new AuthAspect(roles, checker, beans);
    }

    @Bean
    public TokenInterceptor tokenInterceptor(ITokenUserExtractor extractor, RoleProvider roles, PermissionChecker checker,
                                             DlzSecureProperties properties) {
        return new TokenInterceptor(extractor, roles, checker, properties);
    }

    @Bean
    public WebMvcConfigurer dlzSecurityMvc(TokenInterceptor interceptor) {
        return new WebMvcConfigurer() {
            @Override
            public void addInterceptors(InterceptorRegistry registry) {
                registry.addInterceptor(interceptor);
            }
        };
    }
}

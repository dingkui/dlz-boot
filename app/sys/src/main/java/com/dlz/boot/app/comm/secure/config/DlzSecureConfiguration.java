package com.dlz.boot.app.comm.secure.config;

import com.dlz.boot.base.auth.util.ITokenUserExtractor;
import com.dlz.boot.app.comm.secure.util.TokenUtil;
import com.dlz.boot.base.auth.config.AuthAutoConfiguration;
import com.dlz.boot.base.auth.PermissionChecker;
import com.dlz.boot.base.auth.RoleProvider;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Bean;

@AutoConfiguration(before = AuthAutoConfiguration.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@Import(JwtConfiguration.class)
public class DlzSecureConfiguration {
    @Bean
    @ConditionalOnMissingBean
    public ITokenUserExtractor jwtTokenUserExtractor(TokenUtil tokens) {
        return new JwtTokenUserExtractor(tokens);
    }

    @Bean
    @ConditionalOnMissingBean
    public PermissionChecker sysPermissionChecker(RoleProvider roles) {
        return new SysPermissionChecker(roles);
    }

    @Bean
    @ConditionalOnMissingBean
    public RoleProvider sysRoles() {
        return new SysRoleProvider();
    }
}

package com.dlz.boot.core.secure.config;


import com.dlz.boot.comm.constant.Const;
import com.dlz.boot.core.secure.registry.SecureRegistry;
import lombok.AllArgsConstructor;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

/**
 * secure注册默认配置
 *
 * @author dk
 */
@Order
@Configuration(proxyBeanMethods = false)
@AllArgsConstructor
@AutoConfigureBefore(SecureConfiguration.class)
public class RegistryConfiguration{
    /**
     * 安全框架配置
     */
    @Bean
    public SecureRegistry secureRegistry() {
        SecureRegistry secureRegistry = new SecureRegistry();
        secureRegistry.setEnabled(true);
        secureRegistry.excludePathPatterns("/"+ Const.AppName.NAME_PREFIX + "auth/**");
        secureRegistry.excludePathPatterns("/"+Const.AppName.SYSTEM_NAME+"/menu/routes");
        secureRegistry.excludePathPatterns("/"+Const.AppName.SYSTEM_NAME+"/menu/auth-routes");
        secureRegistry.excludePathPatterns("/"+Const.AppName.SYSTEM_NAME+"/menu/top-menu");
        secureRegistry.excludePathPatterns("/"+Const.AppName.SYSTEM_NAME+"/tenant/info");
        secureRegistry.excludePathPatterns("/doc.html");
        secureRegistry.excludePathPatterns("/js/**");
        secureRegistry.excludePathPatterns("/webjars/**");
        secureRegistry.excludePathPatterns("/swagger-resources/**");
        secureRegistry.excludePathPatterns("/favicon.ico");
        secureRegistry.excludePathPatterns("/druid/**");
        return secureRegistry;
    }
}

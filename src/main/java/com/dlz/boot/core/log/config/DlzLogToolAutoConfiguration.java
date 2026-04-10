package com.dlz.boot.core.log.config;

import com.dlz.boot.core.launch.server.ServerInfo;
import com.dlz.boot.core.log.aspect.ApiLogAspect;
import com.dlz.boot.core.log.aspect.LogTraceAspect;
import com.dlz.boot.core.log.event.ApiLogListener;
import com.dlz.boot.core.log.event.ErrorLogListener;
import com.dlz.spring.config.BootConfig;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 日志工具自动配置
 *
 * @author dk
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnWebApplication
@EnableConfigurationProperties(DlzLogProperties.class)
public class DlzLogToolAutoConfiguration {

	@Bean
	public ApiLogAspect apiLogAspect(DlzLogProperties properties) {
		return new ApiLogAspect(properties);
	}

	@Bean
	public LogTraceAspect logTraceAspect() {
		return new LogTraceAspect();
	}

	@Bean
	@ConditionalOnMissingBean(name = "apiLogListener")
	public ApiLogListener apiLogListener(ServerInfo serverInfo, BootConfig bootConfig) {
		return new ApiLogListener( serverInfo, bootConfig);
	}

	@Bean
	@ConditionalOnMissingBean(name = "errorEventListener")
	public ErrorLogListener errorEventListener(ServerInfo serverInfo, BootConfig bootConfig) {
		return new ErrorLogListener( serverInfo, bootConfig);
	}

}

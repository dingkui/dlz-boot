package com.dlz.boot.core.log.config;

import com.dlz.boot.core.launch.props.DlzProperties;
import com.dlz.boot.core.launch.server.ServerInfo;
import com.dlz.boot.core.log.aspect.ApiLogAspect;
import com.dlz.boot.core.log.aspect.LogTraceAspect;
import com.dlz.boot.core.log.event.ApiLogListener;
import com.dlz.boot.core.log.event.ErrorLogListener;
import com.dlz.boot.core.log.event.UsualLogListener;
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
	public ApiLogAspect apiLogAspect() {
		return new ApiLogAspect();
	}

	@Bean
	public LogTraceAspect logTraceAspect() {
		return new LogTraceAspect();
	}



	@Bean
	@ConditionalOnMissingBean(name = "apiLogListener")
	public ApiLogListener apiLogListener(ServerInfo serverInfo, DlzProperties dlzProperties) {
		return new ApiLogListener( serverInfo, dlzProperties);
	}

	@Bean
	@ConditionalOnMissingBean(name = "errorEventListener")
	public ErrorLogListener errorEventListener(ServerInfo serverInfo, DlzProperties dlzProperties) {
		return new ErrorLogListener( serverInfo, dlzProperties);
	}

	@Bean
	@ConditionalOnMissingBean(name = "usualEventListener")
	public UsualLogListener usualEventListener(ServerInfo serverInfo, DlzProperties dlzProperties) {
		return new UsualLogListener( serverInfo, dlzProperties);
	}

}

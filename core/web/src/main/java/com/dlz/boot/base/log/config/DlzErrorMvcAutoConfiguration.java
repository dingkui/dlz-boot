package com.dlz.boot.base.log.config;

import com.dlz.boot.base.log.error.DlzErrorAttributes;
import com.dlz.boot.base.log.error.DlzErrorController;
import lombok.AllArgsConstructor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Import;
import org.springframework.context.ApplicationEventPublisher;
import com.dlz.boot.base.log.error.DlzRestExceptionTranslator;
import com.dlz.boot.base.config.DlzMvcConfiguration;
import com.dlz.boot.base.config.filter.RequestConfiguration;
import com.dlz.boot.base.jackson.JSONMapJacksonConfiguration;
import com.dlz.boot.base.jackson.DlzJacksonProperties;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.autoconfigure.condition.SearchStrategy;
import org.springframework.boot.autoconfigure.web.ServerProperties;
import org.springframework.boot.autoconfigure.web.servlet.error.BasicErrorController;
import org.springframework.boot.autoconfigure.web.servlet.error.ErrorMvcAutoConfiguration;
import org.springframework.boot.web.servlet.error.DefaultErrorAttributes;
import org.springframework.boot.web.servlet.error.ErrorAttributes;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.DispatcherServlet;

import jakarta.servlet.Servlet;

/**
 * 统一异常处理
 *
 * @author dk
 */
@AutoConfiguration(before = ErrorMvcAutoConfiguration.class)
@EnableConfigurationProperties({ServerProperties.class, DlzJacksonProperties.class})
@Import({DlzRestExceptionTranslator.class, DlzMvcConfiguration.class, RequestConfiguration.class, JSONMapJacksonConfiguration.class})
@AllArgsConstructor
@ConditionalOnWebApplication
@ConditionalOnClass({Servlet.class, DispatcherServlet.class})
public class DlzErrorMvcAutoConfiguration {

	private final ServerProperties serverProperties;

	@Bean
	@ConditionalOnMissingBean(value = ErrorAttributes.class, search = SearchStrategy.CURRENT)
	public DefaultErrorAttributes errorAttributes(ApplicationEventPublisher events) {
		return new DlzErrorAttributes(events);
	}

	@Bean
	@ConditionalOnMissingBean(value = ErrorController.class, search = SearchStrategy.CURRENT)
	public BasicErrorController basicErrorController(ErrorAttributes errorAttributes) {
		return new DlzErrorController(errorAttributes, serverProperties.getError());
	}

}

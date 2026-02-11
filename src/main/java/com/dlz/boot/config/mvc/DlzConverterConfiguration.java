package com.dlz.boot.config.mvc;

import com.dlz.boot.comm.convert.EnumToStringConverter;
import com.dlz.boot.comm.convert.StringToEnumConverter;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * dlz enum 《-》 String 转换配置
 *
 * @author dk
 */
@Configuration(proxyBeanMethods = false)
public class DlzConverterConfiguration implements WebMvcConfigurer {

	@Override
	public void addFormatters(FormatterRegistry registry) {
		registry.addConverter(new EnumToStringConverter());
		registry.addConverter(new StringToEnumConverter());
	}

}

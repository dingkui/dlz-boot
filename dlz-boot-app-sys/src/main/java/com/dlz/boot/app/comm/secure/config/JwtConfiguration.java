package com.dlz.boot.app.comm.secure.config;

import com.dlz.boot.app.comm.secure.util.JwtUtil;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Jwt配置类
 *
 * @author dk
 */
@Configuration(proxyBeanMethods = false)
@AllArgsConstructor
@AutoConfigureAfter(RedisAutoConfiguration.class)
@EnableConfigurationProperties({JwtProperties.class})
public class JwtConfiguration implements SmartInitializingSingleton {

	private final JwtProperties jwtProperties;

	@Override
	public void afterSingletonsInstantiated() {
		JwtUtil.setJwtProperties(jwtProperties);
	}
}

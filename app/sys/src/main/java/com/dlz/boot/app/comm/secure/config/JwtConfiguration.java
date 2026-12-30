package com.dlz.boot.app.comm.secure.config;

import com.dlz.boot.app.comm.secure.util.JwtUtil;
import com.dlz.boot.app.comm.secure.util.SecureUtil;
import com.dlz.boot.app.comm.secure.util.TokenUtil;
import com.dlz.boot.app.comm.secure.util.JwtSessions;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(JwtProperties.class)
@Import({JwtUtil.class, SecureUtil.class, JwtSessions.class, TokenUtil.class})
public class JwtConfiguration {
}

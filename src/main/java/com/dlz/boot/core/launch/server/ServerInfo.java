package com.dlz.boot.core.launch.server;

import com.dlz.boot.core.launch.utils.INetUtil;
import lombok.Getter;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * 服务器信息
 *
 * @author dk
 */
@Getter
@Configuration(proxyBeanMethods = false)
public class ServerInfo implements SmartInitializingSingleton {
	private String hostName;
	private String ip;
	@Value("${server.port}")
	private Integer port;
	private String ipWithPort;
	@Override
	public void afterSingletonsInstantiated() {
		this.hostName = INetUtil.getHostName();
		this.ip = INetUtil.getHostIp();
		this.ipWithPort = String.format("%s:%d", ip, port);
	}
}

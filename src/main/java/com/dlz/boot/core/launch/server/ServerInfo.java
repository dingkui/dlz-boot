package com.dlz.boot.core.launch.server;

import com.dlz.boot.comm.util.NetUtil;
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
		this.hostName = NetUtil.getHostName();
		this.ip = NetUtil.getHostIp();
		this.ipWithPort = String.format("%s:%d", ip, port);
	}
}

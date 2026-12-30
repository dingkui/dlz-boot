package com.dlz.boot.base.launch;

import com.dlz.boot.base.util.net.NetUtil;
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
	@Value("${server.port:8080}")
	private Integer port;
	private String ipWithPort;
	@Override
	public void afterSingletonsInstantiated() {
		this.hostName = NetUtil.getHostName();
		this.ip = NetUtil.getHostIp();
		this.ipWithPort = String.format("%s:%d", ip, port);
	}
}

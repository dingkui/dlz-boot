package com.dlz.boot.base.log.utils;

import com.dlz.boot.base.launch.ServerInfo;
import com.dlz.boot.base.log.model.LogAbstract;
import com.dlz.boot.base.util.net.UrlUtil;
import com.dlz.boot.base.util.net.WebUtil;
import com.dlz.boot.base.util.text.StringUtil;
import com.dlz.kit.util.DateUtil;
import org.springframework.core.env.Environment;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Log 相关工具
 *
 * @author dk
 */
public class LogAbstractUtil {

	/**
	 * 向log中添加补齐request的信息
	 *
	 * @param request     请求
	 * @param logAbstract 日志基础类
	 */
	public static void addRequestInfoToLog(HttpServletRequest request, LogAbstract logAbstract) {
		if (!StringUtil.isEmpty(request)) {
			logAbstract.setRemoteIp(WebUtil.getIP(request));
			logAbstract.setUserAgent(request.getHeader(WebUtil.USER_AGENT_HEADER));
			logAbstract.setRequestUri(UrlUtil.getPath(request.getRequestURI()));
			logAbstract.setMethod(request.getMethod());
			// 请求体、查询参数和认证凭据默认不进入日志。
			logAbstract.setCreateBy(WebUtil.getUserAccount(request));
		}
	}

	/**
	 * 向log中添加补齐其他的信息（eg：dlz、server等）
	 *
	 * @param logAbstract     日志基础类
	 * @param environment 配置信息
	 * @param serverInfo      服务信息
	 */
	public static void addOtherInfoToLog(LogAbstract logAbstract, Environment environment, ServerInfo serverInfo) {
		logAbstract.setTraceId(com.dlz.kit.util.id.TraceUtil.getTraceid());
		logAbstract.setServiceId(environment.getProperty("spring.application.name", "application"));
		logAbstract.setServerHost(serverInfo.getHostName());
		logAbstract.setServerIp(serverInfo.getIpWithPort());
		logAbstract.setEnv(String.join(",", environment.getActiveProfiles()));
		logAbstract.setCreateTime(DateUtil.now());
		if (logAbstract.getParams() == null) {
			logAbstract.setParams( "");
		}
	}
}

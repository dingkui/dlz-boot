package com.dlz.boot.core.log.utils;

import com.dlz.boot.comm.utils.StringUtil;
import com.dlz.boot.comm.utils.UrlUtil;
import com.dlz.boot.comm.utils.WebUtil;
import com.dlz.boot.core.launch.props.DlzProperties;
import com.dlz.boot.core.launch.server.ServerInfo;
import com.dlz.boot.core.log.model.LogAbstract;
import com.dlz.boot.core.secure.utils.AuthUtil;
import com.dlz.comm.consts.Str;
import com.dlz.comm.util.DateUtil;

import javax.servlet.http.HttpServletRequest;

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
			logAbstract.setParams(WebUtil.getRequestContent(request));
			logAbstract.setCreateBy(AuthUtil.getUserAccount(request));
		}
	}

	/**
	 * 向log中添加补齐其他的信息（eg：dlz、server等）
	 *
	 * @param logAbstract     日志基础类
	 * @param dlzProperties 配置信息
	 * @param serverInfo      服务信息
	 */
	public static void addOtherInfoToLog(LogAbstract logAbstract, DlzProperties dlzProperties, ServerInfo serverInfo) {
		logAbstract.setServiceId(dlzProperties.getName());
		logAbstract.setServerHost(serverInfo.getHostName());
		logAbstract.setServerIp(serverInfo.getIpWithPort());
		logAbstract.setEnv(dlzProperties.getEnv());
		logAbstract.setCreateTime(DateUtil.now());
		if (logAbstract.getParams() == null) {
			logAbstract.setParams( Str.EMPTY);
		}
	}
}

package com.dlz.boot.base.log.event;

import com.dlz.boot.base.constant.Const;
import com.dlz.boot.base.log.annotation.ApiLog;
import com.dlz.boot.base.log.model.LogApi;
import com.dlz.boot.base.log.utils.LogAbstractUtil;
import com.dlz.boot.base.util.net.WebUtil;
import com.dlz.spring.holder.SpringHolder;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * API日志信息事件发送
 *
 * @author dk
 */
public class ApiLogPublisher {

	public static void publishEvent(String methodName, String methodClass, ApiLog apiLog, long time) {
		HttpServletRequest request = WebUtil.getRequest();
		LogApi logApi = new LogApi();
		logApi.setType(Const.LogEvent.LOG_NORMAL_TYPE);
		logApi.setTitle(apiLog.value());
		logApi.setTime(String.valueOf(time));
		logApi.setMethodClass(methodClass);
		logApi.setMethodName(methodName);
		LogAbstractUtil.addRequestInfoToLog(request, logApi);
		Map<String, Object> event = new HashMap<>(16);
		event.put(Const.LogEvent.EVENT_LOG, logApi);
		SpringHolder.publishEvent(new ApiLogEvent(event));
	}

}

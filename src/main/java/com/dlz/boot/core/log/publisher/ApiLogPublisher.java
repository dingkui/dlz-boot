package com.dlz.boot.core.log.publisher;

import com.dlz.boot.comm.constant.Const;
import com.dlz.boot.comm.utils.WebUtil;
import com.dlz.boot.core.log.annotation.ApiLog;
import com.dlz.boot.core.log.event.ApiLogEvent;
import com.dlz.boot.core.log.model.LogApi;
import com.dlz.boot.core.log.utils.LogAbstractUtil;
import com.dlz.framework.holder.SpringHolder;

import javax.servlet.http.HttpServletRequest;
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

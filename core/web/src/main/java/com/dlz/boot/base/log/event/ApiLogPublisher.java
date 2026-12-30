package com.dlz.boot.base.log.event;

import com.dlz.boot.base.constant.Const;
import com.dlz.boot.base.log.annotation.ApiLog;
import com.dlz.boot.base.log.model.LogApi;
import com.dlz.boot.base.log.utils.LogAbstractUtil;
import com.dlz.boot.base.util.net.WebUtil;
import com.dlz.boot.base.launch.ServerInfo;
import org.springframework.core.env.Environment;
import org.springframework.context.ApplicationEventPublisher;
import lombok.RequiredArgsConstructor;
import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * API日志信息事件发送
 *
 * @author dk
 */
@RequiredArgsConstructor
public class ApiLogPublisher {
    private final ApplicationEventPublisher events;
    private final Environment environment;
    private final ServerInfo serverInfo;

	public void publishEvent(String methodName, String methodClass, ApiLog apiLog, long time) {
        publishEvent(methodName, methodClass, apiLog, time, null);
    }

    public void publishEvent(String methodName, String methodClass, ApiLog apiLog, long time, Throwable failure) {
		HttpServletRequest request = WebUtil.getRequest();
		LogApi logApi = new LogApi();
		logApi.setType(Const.LogEvent.LOG_NORMAL_TYPE);
        logApi.setSuccess(failure == null);
        // 异常消息中可能包含提交的凭据或 SQL，只写入异常类型。
        logApi.setErrorMsg(failure == null ? null : failure.getClass().getSimpleName());
		logApi.setTitle(apiLog.value());
		logApi.setTime(String.valueOf(time));
		logApi.setMethodClass(methodClass);
		logApi.setMethodName(methodName);
		LogAbstractUtil.addRequestInfoToLog(request, logApi);
		LogAbstractUtil.addOtherInfoToLog(logApi, environment, serverInfo);
		Map<String, Object> event = new HashMap<>(16);
		event.put(Const.LogEvent.EVENT_LOG, logApi);
		events.publishEvent(new ApiLogEvent(event));
	}

}

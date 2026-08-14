package com.dlz.boot.base.log.event;

import com.dlz.boot.base.constant.Const;
import com.dlz.boot.base.log.model.LogError;
import com.dlz.boot.base.log.utils.LogAbstractUtil;
import com.dlz.boot.base.util.net.WebUtil;
import com.dlz.kit.util.ExceptionUtils;
import com.dlz.kit.util.StringUtils;
import com.dlz.spring.holder.SpringHolder;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * 异常信息事件发送
 *
 * @author dk
 */
public class ErrorLogPublisher {

	public static void publishEvent(Throwable error, String requestUri) {
		HttpServletRequest request = WebUtil.getRequest();
		LogError logError = new LogError();
		logError.setRequestUri(requestUri);
		if (StringUtils.isNotEmpty(error)) {
			logError.setStackTrace(ExceptionUtils.getStackTrace(error));
			logError.setExceptionName(error.getClass().getName());
			logError.setMessage(error.getMessage());
			StackTraceElement[] elements = error.getStackTrace();
			if (StringUtils.isNotEmpty(elements)) {
				StackTraceElement element = elements[0];
				logError.setMethodName(element.getMethodName());
				logError.setMethodClass(element.getClassName());
				logError.setFileName(element.getFileName());
				logError.setLineNumber(element.getLineNumber());
			}
		}
		LogAbstractUtil.addRequestInfoToLog(request, logError);
		Map<String, Object> event = new HashMap<>(16);
		event.put(Const.LogEvent.EVENT_LOG, logError);
		SpringHolder.publishEvent(new ErrorLogEvent(event));
	}

}

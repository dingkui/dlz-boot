package com.dlz.boot.core.log.publisher;

import com.dlz.boot.comm.constant.Const;
import com.dlz.boot.comm.utils.WebUtil;
import com.dlz.boot.core.log.event.ErrorLogEvent;
import com.dlz.boot.core.log.model.LogError;
import com.dlz.boot.core.log.utils.LogAbstractUtil;
import com.dlz.comm.util.ExceptionUtils;
import com.dlz.comm.util.StringUtils;
import com.dlz.framework.holder.SpringHolder;

import javax.servlet.http.HttpServletRequest;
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

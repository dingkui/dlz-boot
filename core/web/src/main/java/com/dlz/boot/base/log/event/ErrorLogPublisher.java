package com.dlz.boot.base.log.event;

import com.dlz.boot.base.constant.Const;
import com.dlz.boot.base.log.model.LogError;
import com.dlz.boot.base.log.utils.LogAbstractUtil;
import com.dlz.boot.base.util.net.WebUtil;
import com.dlz.boot.base.config.error.ErrorUtil;
import com.dlz.boot.base.api.WebFailure;
import com.dlz.boot.base.log.config.DlzLogProperties;
import org.springframework.context.event.EventListener;

import com.dlz.boot.base.launch.ServerInfo;
import org.springframework.core.env.Environment;
import org.springframework.context.ApplicationEventPublisher;
import lombok.RequiredArgsConstructor;
import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * 异常信息事件发送
 *
 * @author dk
 */
@RequiredArgsConstructor
public class ErrorLogPublisher {
    private final ApplicationEventPublisher events;
    private final Environment environment;
    private final ServerInfo serverInfo;
    private final DlzLogProperties properties;

    @EventListener
    public void onFailure(WebFailure failure) {
        if (properties.getErrorLog()) {
            publishEvent(failure.error(), failure.requestUri());
        }
    }

	public void publishEvent(Throwable error, String requestUri) {
		HttpServletRequest request = WebUtil.getRequest();
		LogError logError = new LogError();
		logError.setRequestUri(requestUri);
		if (error != null) {
            ErrorUtil.initErrorInfo(error, logError);
        }
        LogAbstractUtil.addRequestInfoToLog(request, logError);
		LogAbstractUtil.addOtherInfoToLog(logError, environment, serverInfo);
		Map<String, Object> event = new HashMap<>(16);
		event.put(Const.LogEvent.EVENT_LOG, logError);
		events.publishEvent(new ErrorLogEvent(event));
	}

}

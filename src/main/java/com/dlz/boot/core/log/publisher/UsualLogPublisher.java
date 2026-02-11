package com.dlz.boot.core.log.publisher;

import com.dlz.boot.comm.constant.Const;
import com.dlz.boot.comm.utils.WebUtil;
import com.dlz.boot.core.log.event.UsualLogEvent;
import com.dlz.boot.core.log.model.LogUsual;
import com.dlz.boot.core.log.utils.LogAbstractUtil;
import com.dlz.framework.holder.SpringHolder;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * 日志信息事件发送
 *
 * @author dk
 */
public class UsualLogPublisher {

	public static void publishEvent(String level, String id, String data) {
		HttpServletRequest request = WebUtil.getRequest();
		LogUsual logUsual = new LogUsual();
		logUsual.setLogLevel(level);
		logUsual.setLogId(id);
		logUsual.setLogData(data);
		Thread thread = Thread.currentThread();
		StackTraceElement[] trace = thread.getStackTrace();
		if (trace.length > 3) {
			logUsual.setMethodClass(trace[3].getClassName());
			logUsual.setMethodName(trace[3].getMethodName());
		}
		LogAbstractUtil.addRequestInfoToLog(request, logUsual);
		Map<String, Object> event = new HashMap<>(16);
		event.put(Const.LogEvent.EVENT_LOG, logUsual);
		SpringHolder.publishEvent(new UsualLogEvent(event));
	}

}

package com.dlz.boot.base.config.error;

import com.dlz.boot.base.log.model.LogError;
import com.dlz.kit.util.DateUtil;
import com.dlz.kit.util.ExceptionUtils;
import com.dlz.kit.util.StringUtils;

/**
 * 异常工具类
 *
 * @author dk
 */
public class ErrorUtil {

	/**
	 * 初始化异常信息
	 *
	 * @param error 异常
	 * @param event 异常事件封装
	 */
	public static void initErrorInfo(Throwable error, LogError event) {
		// 堆栈信息
		event.setStackTrace(ExceptionUtils.getStackTrace(error));
		event.setExceptionName(error.getClass().getName());
		event.setMessage(error.getMessage());
		event.setCreateTime(DateUtil.now());
		StackTraceElement[] elements = error.getStackTrace();
		if (StringUtils.isNotEmpty(elements)) {
			// 报错的类信息
			StackTraceElement element = elements[0];
			event.setMethodClass(element.getClassName());
			event.setFileName(element.getFileName());
			event.setMethodName(element.getMethodName());
			event.setLineNumber(element.getLineNumber());
		}
	}
}

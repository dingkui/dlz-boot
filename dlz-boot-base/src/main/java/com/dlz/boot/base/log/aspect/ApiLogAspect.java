package com.dlz.boot.base.log.aspect;

import com.dlz.boot.base.log.annotation.ApiLog;
import com.dlz.boot.base.log.config.DlzLogProperties;
import com.dlz.boot.base.log.event.ApiLogPublisher;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

/**
 * 操作日志使用spring event异步入库
 *
 * @author dk
 */
@Slf4j
@Aspect
@AllArgsConstructor
public class ApiLogAspect {
    private final DlzLogProperties properties;

	@Around("@annotation(apiLog)")
	public Object around(ProceedingJoinPoint point, ApiLog apiLog) throws Throwable {
        if(!properties.getApiLog()){
            return point.proceed();
        }
		//获取类名
		String className = point.getTarget().getClass().getName();
		//获取方法
		String methodName = point.getSignature().getName();
		// 发送异步日志事件
		long beginTime = System.currentTimeMillis();
		//执行方法
		Object result = point.proceed();
		//执行时长(毫秒)
		long time = System.currentTimeMillis() - beginTime;
		//记录日志
		ApiLogPublisher.publishEvent(methodName, className, apiLog, time);
		return result;
	}

}

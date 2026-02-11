package com.dlz.boot.core.log.aspect;

import com.dlz.comm.util.encry.TraceUtil;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;

/**
 * 为异步方法添加traceId
 *
 * @author dk
 */
@Aspect
public class LogTraceAspect {

	@Pointcut("@annotation(org.springframework.scheduling.annotation.Async)")
	public void logPointCut() {
	}

	@Around("logPointCut()")
	public Object around(ProceedingJoinPoint point) throws Throwable {
		try {
			TraceUtil.setTraceId();
			return point.proceed();
		} finally {
			TraceUtil.clearTraceId();
		}
	}
}

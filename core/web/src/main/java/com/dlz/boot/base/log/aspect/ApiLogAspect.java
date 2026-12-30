package com.dlz.boot.base.log.aspect;

import com.dlz.boot.base.log.annotation.ApiLog;
import com.dlz.boot.base.log.config.DlzLogProperties;
import com.dlz.boot.base.log.event.ApiLogPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

@Slf4j
@Aspect
@RequiredArgsConstructor
public class ApiLogAspect {
    private final DlzLogProperties properties;
    private final ApiLogPublisher publisher;

    @Around("@annotation(apiLog)")
    public Object around(ProceedingJoinPoint point, ApiLog apiLog) throws Throwable {
        if (!properties.getApiLog()) {
            return point.proceed();
        }
        long start = System.nanoTime();
        Throwable failure = null;
        try {
            return point.proceed();
        } catch (Throwable error) {
            failure = error;
            throw error;
        } finally {
            try {
                publisher.publishEvent(point.getSignature().getName(), point.getTarget().getClass().getName(),
                        apiLog, (System.nanoTime() - start) / 1_000_000, failure);
            } catch (RuntimeException loggingFailure) {
                // 监听器失败不能覆盖原始业务结果或异常。
                log.warn("API 日志发布失败，异常类型 {}", loggingFailure.getClass().getName());
            }
        }
    }
}

package com.dlz.boot.cache;

import com.dlz.kit.cache.ICache;
import com.dlz.kit.json.JSONMap;
import java.io.Serializable;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.aop.support.AopUtils;

@Aspect
@RequiredArgsConstructor
public class CacheAspect {
    private final ICache cache;

    private Method method(JoinPoint point) {
        return AopUtils.getMostSpecificMethod(((MethodSignature) point.getSignature()).getMethod(),
                point.getTarget().getClass());
    }

    private String key(JoinPoint point, Method method, String expression) {
        JSONMap values = new JSONMap();
        Object[] args = point.getArgs();
        var parameters = method.getParameters();
        for (int i = 0; i < parameters.length; i++) {
            values.put(parameters[i].getName(), args[i]);
            values.put("p" + i, args[i]);
        }
        String rule = expression.isBlank() ? "$method" : expression;
        return Arrays.stream(rule.split("\\+")).map(String::trim).map(part -> {
            if ("$method".equals(part)) return method.toGenericString();
            if (part.startsWith("$if:")) {
                try {
                    return Class.forName(part.substring(4)).asSubclass(ICacheKeyIf.class)
                            .getDeclaredConstructor().newInstance().getKey(method, values);
                } catch (ReflectiveOperationException e) {
                    throw new IllegalArgumentException("Invalid cache key provider", e);
                }
            }
            Object value = values.getStr(part, null);
            if (value == null) throw new IllegalArgumentException("Missing cache key " + part + " on " + method);
            return value.toString().replace("%", "%25").replace(":", "%3A");
        }).collect(Collectors.joining(":"));
    }

    @Around("@annotation(annotation)")
    public Object load(ProceedingJoinPoint point, CacheAnno annotation) throws Throwable {
        Method method = method(point);
        String name = annotation.value().isEmpty() ? method.getDeclaringClass().getName() : annotation.value();
        String key = key(point, method, annotation.key());
        Object value = cache.get(name, key, method.getGenericReturnType());
        if (value != null) return value;
        Object loaded = point.proceed();
        if (loaded instanceof Serializable item) {
            long millis = annotation.cacheTime();
            int seconds = millis <= 0 ? -1 : Math.toIntExact(1 + (millis - 1) / 1000);
            cache.put(name, key, item, seconds);
        }
        return loaded;
    }

    @AfterReturning("@annotation(annotation)")
    public void evict(JoinPoint point, CacheEvictAnno annotation) {
        Method method = method(point);
        String name = annotation.value().isEmpty() ? method.getDeclaringClass().getName() : annotation.value();
        if (annotation.key().isBlank()) cache.removeAll(name);
        else cache.remove(name, key(point, method, annotation.key()));
    }
}

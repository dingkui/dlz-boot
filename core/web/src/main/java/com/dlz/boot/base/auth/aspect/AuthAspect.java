package com.dlz.boot.base.auth.aspect;

import com.dlz.boot.base.auth.annotation.PreAuth;
import com.dlz.boot.base.auth.util.AuthUtil;
import com.dlz.boot.base.auth.exception.SecureException;
import com.dlz.boot.base.api.ResultCode;
import com.dlz.boot.base.auth.PermissionChecker;
import com.dlz.boot.base.auth.RoleProvider;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.context.expression.BeanFactoryResolver;
import org.springframework.context.expression.MethodBasedEvaluationContext;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.annotation.Order;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import java.lang.reflect.Method;

@Aspect
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class AuthAspect {
    private final ExpressionParser parser = new SpelExpressionParser();
    private final DefaultParameterNameDiscoverer parameters = new DefaultParameterNameDiscoverer();
    private final AuthExpressions expressions;
    private final BeanFactoryResolver resolver;

    public AuthAspect(RoleProvider roles, PermissionChecker checker, BeanFactory beans) {
        this.expressions = new AuthExpressions(roles, checker);
        this.resolver = new BeanFactoryResolver(beans);
    }

    public static PreAuth rule(Method method, Class<?> type) {
        PreAuth rule = AnnotatedElementUtils.findMergedAnnotation(method, PreAuth.class);
        return rule != null ? rule : AnnotatedElementUtils.findMergedAnnotation(type, PreAuth.class);
    }

    @Around("@annotation(com.dlz.boot.base.auth.annotation.PreAuth) || @within(com.dlz.boot.base.auth.annotation.PreAuth)")
    public Object preAuth(ProceedingJoinPoint point) throws Throwable {
        Class<?> type = point.getTarget().getClass();
        Method method = AopUtils.getMostSpecificMethod(((MethodSignature) point.getSignature()).getMethod(), type);
        PreAuth rule = rule(method, type);
        if (rule == null) {
            throw new SecureException(ResultCode.FORBIDDEN);
        }
        if ("permitAll()".equals(rule.value().trim())) {
            return point.proceed();
        }
        AuthUtil.getAuthedUser();
        var context = new MethodBasedEvaluationContext(expressions, method, point.getArgs(), parameters);
        context.setBeanResolver(resolver);
        if (!Boolean.TRUE.equals(parser.parseExpression(rule.value()).getValue(context, Boolean.class))) {
            throw new SecureException(ResultCode.FORBIDDEN);
        }
        return point.proceed();
    }
}

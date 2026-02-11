package com.dlz.boot.app.sys.auth.aspect;

import com.dlz.boot.comm.api.ResultCode;
import com.dlz.boot.comm.utils.ClassUtil;
import com.dlz.boot.comm.utils.StringUtil;
import com.dlz.boot.core.secure.exception.SecureException;
import com.dlz.boot.core.secure.utils.AuthUtil;
import com.dlz.comm.exception.SystemException;
import com.dlz.comm.util.StringUtils;
import com.dlz.comm.util.ValUtil;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.expression.BeanFactoryResolver;
import org.springframework.core.MethodParameter;
import org.springframework.expression.EvaluationException;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.lang.NonNull;

import java.lang.reflect.Method;

/**
 * AOP 鉴权
 *
 * @author dk
 */
@Aspect
public class AuthAspect implements ApplicationContextAware {
	/**
	 * 表达式处理
	 */
	private static final ExpressionParser EXPRESSION_PARSER = new SpelExpressionParser();

	/**
	 * 切 方法 和 类上的 @PreAuth 注解
	 *
	 * @param point 切点
	 * @return Object
	 * @throws Throwable 没有权限的异常
	 */
	@Around("@annotation(com.dlz.boot.app.sys.auth.aspect.PreAuth) || @within(com.dlz.boot.app.sys.auth.aspect.PreAuth)")
	public Object preAuth(ProceedingJoinPoint point) throws Throwable {
		MethodSignature ms = (MethodSignature) point.getSignature();
		Method method = ms.getMethod();
		// 读取权限注解，优先方法上，没有则读取类
		PreAuth preAuth = ClassUtil.getAnnotation(method, PreAuth.class);
		// 判断表达式
		String condition = preAuth.value();
		Expression expression = EXPRESSION_PARSER.parseExpression(condition);
		// 方法参数值
		Object[] args = point.getArgs();
		StandardEvaluationContext context = getEvaluationContext(method, args);
		String msg=null;
		try {
			if(!expression.getValue(context, Boolean.class)){
				msg = StringUtils.formatMsg("无权限!tartget:{}.{} preAuth:{}",
						method.getDeclaringClass().getName(),method.getName(),condition);
			}
		}catch (EvaluationException e){
			msg = StringUtils.formatMsg("权限表达式执行有误!tartget:{}.{} preAuth:{}",
					method.getDeclaringClass().getName(),method.getName(),condition);
			throw new SystemException(msg,e);
		}
		if(msg!=null){
			throw new SecureException(ResultCode.FORBIDDEN,new RuntimeException(msg));
		}

		return point.proceed();
	}

	/**
	 * 获取方法上的参数
	 *
	 * @param method 方法
	 * @param args   变量
	 * @return {SimpleEvaluationContext}
	 */
	private StandardEvaluationContext getEvaluationContext(Method method, Object[] args) {
		// 初始化Sp el表达式上下文，并设置 AuthFun
		StandardEvaluationContext context = new StandardEvaluationContext(AuthFun.me);
		// 设置表达式支持spring bean
		context.setBeanResolver(new BeanFactoryResolver(applicationContext));
		for (int i = 0; i < args.length; i++) {
			// 读取方法参数
			MethodParameter methodParam = ClassUtil.getMethodParameter(method, i);
			// 设置方法 参数名和值 为sp el变量
			context.setVariable(methodParam.getParameterName(), args[i]);
		}
		return context;
	}

	private ApplicationContext applicationContext;

	@Override
	public void setApplicationContext(@NonNull ApplicationContext applicationContext) throws BeansException {
		this.applicationContext = applicationContext;
	}

}

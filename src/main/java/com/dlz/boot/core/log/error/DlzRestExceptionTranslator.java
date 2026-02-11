package com.dlz.boot.core.log.error;

import com.dlz.boot.comm.api.R;
import com.dlz.boot.comm.api.ResultCode;
import com.dlz.boot.comm.utils.UrlUtil;
import com.dlz.boot.comm.utils.WebUtil;
import com.dlz.boot.core.log.config.DlzLogProperties;
import com.dlz.boot.core.log.publisher.ErrorLogPublisher;
import com.dlz.boot.core.secure.exception.SecureException;
import com.dlz.comm.exception.ValidateException;
import com.dlz.comm.util.ExceptionUtils;
import com.dlz.comm.util.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.DispatcherServlet;

import javax.servlet.Servlet;
import javax.servlet.http.HttpServletResponse;

/**
 * 未知异常转译和发送，方便监听，对未知异常统一处理。Order 排序优先级低
 *
 * @author dk
 */
@Slf4j
@Order
@RequiredArgsConstructor
@Configuration(proxyBeanMethods = false)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnClass({ Servlet.class, DispatcherServlet.class })
@RestControllerAdvice
public class DlzRestExceptionTranslator {

	private final DlzLogProperties properties;

	@ExceptionHandler(SecureException.class)
	@ResponseStatus(HttpStatus.OK)
	public R handleError(SecureException e) {
		log.warn(e.getResultCode().getMessage()+"："+ e.getMessage());
		return R.fail(e.getResultCode());
	}

	@ExceptionHandler(ValidateException.class)
	@ResponseStatus(HttpStatus.OK)
	public R handleError(ValidateException e) {
		log.warn("校验异常："+ e.getMessage());
		return R.fail(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
	}

	@ExceptionHandler(Throwable.class)
	@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
	public R handleError(Throwable e) {
		log.error("服务器异常"+ ExceptionUtils.getStackTrace(e));
		if (properties.getErrorLog()) {
			//发送服务异常事件
			ErrorLogPublisher.publishEvent(e, UrlUtil.getPath(WebUtil.getRequest().getRequestURI()));
		}
		return R.fail(ResultCode.INTERNAL_SERVER_ERROR, (StringUtils.isEmpty(e.getMessage()) ? ResultCode.INTERNAL_SERVER_ERROR.getMessage() : e.getMessage()));
	}

}

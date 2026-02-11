package com.dlz.boot.core.secure.interceptor;

import com.dlz.boot.comm.api.R;
import com.dlz.boot.comm.api.ResultCode;
import com.dlz.boot.comm.utils.WebUtil;
import com.dlz.boot.core.secure.utils.AuthUtil;
import com.dlz.comm.consts.Charsets;
import com.dlz.comm.util.JacksonUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Objects;

/**
 * 签名认证拦截器
 *
 * @author dk
 */
@Slf4j
@AllArgsConstructor
public class TokenInterceptor extends HandlerInterceptorAdapter {

	@Override
	public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) {
		if (null == AuthUtil.getUser()) {
			log.warn("认证失败，请求接口：{}，请求IP：{}，请求参数：{}", request.getRequestURI(), WebUtil.getIP(request), JacksonUtil.getJson(request.getParameterMap()));
			R result = R.fail(ResultCode.UN_AUTHORIZED);
			result.setMsg("登录会话已过期，请重新登录");
			response.setCharacterEncoding(Charsets.UTF_8_NAME);
			response.addHeader(Charsets.CONTENT_TYPE_NAME, MediaType.APPLICATION_JSON_VALUE);
			response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			try {
				response.getWriter().write(Objects.requireNonNull(JacksonUtil.getJson(result)));
			} catch (IOException ex) {
				log.error(ex.getMessage());
			}
			return false;
		}
		return true;
	}

}

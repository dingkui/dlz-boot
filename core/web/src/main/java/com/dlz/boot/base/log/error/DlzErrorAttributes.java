package com.dlz.boot.base.log.error;

import com.dlz.boot.base.api.R;
import com.dlz.boot.base.api.ResultCode;
import com.dlz.boot.base.api.WebFailure;
import org.springframework.context.ApplicationEventPublisher;
import lombok.RequiredArgsConstructor;
import com.dlz.kit.json.JSONMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.web.servlet.error.DefaultErrorAttributes;
import org.springframework.lang.Nullable;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.WebRequest;

import java.util.Map;

/**
 * 全局异常处理
 *
 * @author dk
 */
@Slf4j
@RequiredArgsConstructor
public class DlzErrorAttributes extends DefaultErrorAttributes {
	private final ApplicationEventPublisher events;

	@Override
	public Map<String, Object> getErrorAttributes(WebRequest webRequest, ErrorAttributeOptions options) {
		String requestUri = this.getAttr(webRequest, "jakarta.servlet.error.request_uri");
		Integer status = this.getAttr(webRequest, "jakarta.servlet.error.status_code");
		Throwable error = getError(webRequest);
		R result;
		if (error == null) {
			if(Integer.valueOf(404).equals(status)){
//				log.warn("URL:{} error status:{}", requestUri, status);
				result = R.fail(ResultCode.NOT_FOUND);
			}else{
				log.error("URL:{} error status:{}", requestUri, status);
				result = R.fail(ResultCode.FAILURE, "系统未知异常[HttpStatus]:" + status);
			}
		} else {
			log.error(String.format("URL:%s error status:%d", requestUri, status), error);
			result = R.fail(status == null ? 500 : status, ResultCode.INTERNAL_SERVER_ERROR.getMessage());
		}
		//发送服务异常事件
		events.publishEvent(new WebFailure(error, requestUri));
		return new JSONMap(result);
	}

	@Nullable
	private <T> T getAttr(WebRequest webRequest, String name) {
		return (T) webRequest.getAttribute(name, RequestAttributes.SCOPE_REQUEST);
	}

}

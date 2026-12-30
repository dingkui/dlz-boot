package com.dlz.boot.base.log.error;

import com.dlz.boot.base.api.R;
import com.dlz.boot.base.api.ResultCode;
import com.dlz.boot.base.api.WebFailure;
import com.dlz.kit.exception.ValidateException;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import jakarta.servlet.http.HttpServletRequest;

@Slf4j
@Order
@RequiredArgsConstructor
@RestControllerAdvice
public class DlzRestExceptionTranslator {
    private final ApplicationEventPublisher events;

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public R invalidBody() {
        return R.fail(ResultCode.MSG_NOT_READABLE);
    }

    @ExceptionHandler(ValidateException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public R handleError(ValidateException e) {
        return R.fail(400, e.getMsg());
    }

    @ExceptionHandler(Throwable.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public R handleError(Throwable e, HttpServletRequest request) {
        log.error("服务器异常", e);
        events.publishEvent(new WebFailure(e, request.getRequestURI()));
        return R.fail(ResultCode.INTERNAL_SERVER_ERROR);
    }
}

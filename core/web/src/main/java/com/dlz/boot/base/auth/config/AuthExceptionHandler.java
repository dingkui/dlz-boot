package com.dlz.boot.base.auth.config;

import com.dlz.boot.base.api.R;
import com.dlz.boot.base.auth.exception.SecureException;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** 仅使用 auth 时也返回与 base 一致的 HTTP 状态和错误体。 */
@RestControllerAdvice
@Order(-1)
public class AuthExceptionHandler {
    @ExceptionHandler(SecureException.class)
    public ResponseEntity<R> denied(SecureException error) {
        return ResponseEntity.status(error.getResultCode().getCode()).body(R.fail(error.getResultCode()));
    }
}

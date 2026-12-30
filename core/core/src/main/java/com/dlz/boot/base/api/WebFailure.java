package com.dlz.boot.base.api;

/** Web 异常通知，不依赖日志实现。 */
public record WebFailure(Throwable error, String requestUri) {
}

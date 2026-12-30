package com.dlz.boot.base.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Legacy API scan path. Cache settings are bound by CacheProperties. */
@ConfigurationProperties("dlz.fw")
public record DlzProperties(String apiScanPath) {
}

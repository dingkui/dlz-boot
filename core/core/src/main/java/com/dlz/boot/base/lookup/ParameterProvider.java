package com.dlz.boot.base.lookup;

import java.util.Optional;

/** 业务参数。与数据源、密钥等应用启动配置隔离。 */
@FunctionalInterface
public interface ParameterProvider {
    Optional<String> find(String key);

    default String get(String key, String fallback) {
        return find(key).orElse(fallback);
    }

    default int getInt(String key, int fallback) {
        try {
            return find(key).map(Integer::parseInt).orElse(fallback);
        } catch (NumberFormatException invalid) {
            return fallback;
        }
    }
}

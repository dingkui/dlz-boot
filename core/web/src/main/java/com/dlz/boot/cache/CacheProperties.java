package com.dlz.boot.cache;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties("dlz.cache")
public class CacheProperties {
    public enum Type { MEMORY, REDIS }

    private Type type = Type.MEMORY;
    private boolean anno;
    private final Redis redis = new Redis();

    @Getter
    @Setter
    public static class Redis {
        private String host;
        private int port = 6379;
        private int database;
        private int timeout = 2000;
        private String password;
        private String prefix;
    }
}

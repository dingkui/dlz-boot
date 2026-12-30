package com.dlz.boot.redis;

import java.time.Duration;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties("dlz.redis")
public class RedisQueueProperties {
    private String host;
    private int port = 6379;
    private String password;
    private int database;
    private int timeout = 2000;
    private String prefix = "auto";
    private final Queue queue = new Queue();
    private final Timer timer = new Timer();

    @Getter
    @Setter
    public static class Timer {
        private boolean enabled = true;
        private Duration interval = Duration.ofSeconds(1);
        private int batchSize = 100;
        private Set<String> queues = new LinkedHashSet<>();
    }

    @Getter
    @Setter
    public static class Queue {
        private int retries;
        private int maxWorkers = 16;
    }
}

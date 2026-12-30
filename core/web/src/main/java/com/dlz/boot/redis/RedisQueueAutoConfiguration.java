package com.dlz.boot.redis;

import com.dlz.kit.redis.JedisExecutor;
import com.dlz.kit.redis.timer.RedisTimer;
import com.dlz.kit.redis.key.IKeyMaker;
import com.dlz.kit.redis.key.RedisKeyMaker;
import com.dlz.kit.redis.queue.ARedisQueueConsumer;
import com.dlz.kit.redis.queue.RedisQueue;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import redis.clients.jedis.JedisPool;

@AutoConfiguration
@EnableConfigurationProperties(RedisQueueProperties.class)
public class RedisQueueAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean
    IKeyMaker redisKeyMaker(RedisQueueProperties settings, Environment environment) {
        String prefix = settings.getPrefix();
        if ("auto".equals(prefix)) {
            prefix = environment.getProperty("spring.application.name", "dlz") + "."
                    + environment.getProperty("spring.profiles.active", "default");
        }
        return new RedisKeyMaker(prefix);
    }

    // Blocking reads never compete with cache and queue commands.
    static final class QueuePools implements AutoCloseable {
        final JedisPool writers;
        final JedisPool readers;

        QueuePools(RedisQueueProperties settings) {
            int max = settings.getQueue().getMaxWorkers();
            if (settings.getHost() == null || settings.getHost().isBlank()) {
                throw new IllegalArgumentException("dlz.redis.host is required for @EnableRedisQueue");
            }
            if (settings.getTimeout() <= 0 || max <= 0 || settings.getQueue().getRetries() < 0) {
                throw new IllegalArgumentException("Invalid dlz.redis timeout, queue.max-workers or queue.retries");
            }
            writers = create(settings, 8);
            try {
                try (var jedis = writers.getResource()) {
                    jedis.ping();
                }
                readers = create(settings, max);
            } catch (RuntimeException error) {
                writers.close();
                throw error;
            }
        }

        private JedisPool create(RedisQueueProperties settings, int size) {
            return JedisExecutor.createPool(settings.getHost(), settings.getPort(), settings.getTimeout(),
                    settings.getPassword(), settings.getDatabase(), size);
        }

        @Override
        public void close() {
            try {
                readers.close();
            } finally {
                writers.close();
            }
        }
    }

    @Bean
    QueuePools redisQueuePools(RedisQueueProperties settings) {
        return new QueuePools(settings);
    }

    @Bean
    JedisExecutor redisQueueExecutor(QueuePools pools, IKeyMaker keys) {
        return new JedisExecutor(pools.writers, keys);
    }

    @Bean
    RedisQueue redisQueue(JedisExecutor executor, QueuePools pools) {
        return new RedisQueue(executor, pools.readers);
    }

    @Bean
    RedisTimer redisTimer(RedisQueue queue) {
        return queue.timer();
    }

    @Bean
    RedisQueueLifecycle redisQueueLifecycle(RedisQueue queue, RedisQueueProperties settings,
            ObjectProvider<ARedisQueueConsumer<?>> consumers) {
        return new RedisQueueLifecycle(queue, settings, consumers.orderedStream().toList());
    }
}

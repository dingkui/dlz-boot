package com.dlz.boot.cache;

import com.dlz.kit.cache.CacheUtil;
import com.dlz.kit.cache.ICache;
import com.dlz.kit.cache.MemoryCache;
import com.dlz.kit.cache.redis.RedisCache;
import com.dlz.kit.redis.JedisExecutor;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import org.springframework.util.ClassUtils;

@AutoConfiguration
@EnableConfigurationProperties(CacheProperties.class)
public class DlzCacheAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean(ICache.class)
    ICache dlzCache(CacheProperties settings, Environment environment, BeanFactory beans) {
        if (settings.getType() == CacheProperties.Type.MEMORY) return new MemoryCache();
        ClassLoader loader = ClassUtils.getDefaultClassLoader();
        if (!ClassUtils.isPresent("com.dlz.kit.cache.redis.RedisCache", loader)
                || !ClassUtils.isPresent("com.dlz.kit.redis.JedisExecutor", loader)
                || !ClassUtils.isPresent("redis.clients.jedis.JedisPool", loader)) {
            throw new IllegalStateException("dlz.cache.type=redis requires top.dlzio:dlz-redis");
        }
        return RedisFactory.create(settings.getRedis(), environment, beans);
    }

    @Bean
    AutoCloseable dlzCacheBinding(ICache cache) {
        CacheUtil.init(cache);
        return () -> CacheUtil.release(cache);
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "dlz.cache", name = "anno", havingValue = "true")
    CacheAspect dlzCacheAspect(ICache cache) {
        return new CacheAspect(cache);
    }

    // Do not load Redis classes on the default in-memory path.
    private static final class RedisFactory {
        static ICache create(CacheProperties.Redis legacy, Environment env, BeanFactory beans) {
            // A cache-specific connection remains independent. Never mix its credentials with dlz.redis.
            boolean dedicated = legacy.getHost() != null || env.containsProperty("dlz.cache.redis.port")
                    || env.containsProperty("dlz.cache.redis.database") || env.containsProperty("dlz.cache.redis.password")
                    || env.containsProperty("dlz.cache.redis.timeout");
            CacheProperties.Redis config = dedicated ? legacy :
                    Binder.get(env).bindOrCreate("dlz.redis", CacheProperties.Redis.class);
            if (config.getHost() == null || config.getHost().isBlank()) {
                throw new IllegalStateException(dedicated ? "dlz.cache.redis.host is required for a dedicated cache" :
                        "dlz.redis.host or dlz.cache.redis.host is required");
            }
            String prefix = config.getPrefix();
            if (prefix == null || (!dedicated && "auto".equals(prefix))) {
                prefix = env.getProperty("spring.application.name", "dlz") + "."
                        + env.getProperty("spring.profiles.active", "default");
            }
            if (!dedicated) {
                // Keep SCAN-based cache eviction away from queues, even for identical logical names.
                if (prefix.isBlank()) throw new IllegalStateException("dlz.redis.prefix must not be blank");
                prefix = legacy.getPrefix() != null ? legacy.getPrefix() : prefix + ".cache";
                // Only the queue auto-configuration's own executor shares these settings.
                if (beans.containsBean("redisQueueExecutor")) {
                    return RedisCache.using(beans.getBean("redisQueueExecutor", JedisExecutor.class), prefix);
                }
            }
            RedisCache cache = new RedisCache(config.getHost(), config.getPort(), config.getTimeout(),
                    config.getPassword(), config.getDatabase(), prefix);
            try {
                cache.execute(jedis -> jedis.ping());
                return cache;
            } catch (RuntimeException failure) {
                cache.close();
                throw new IllegalStateException("Cannot connect to Redis for dlz.cache.type=redis", failure);
            }
        }
    }
}

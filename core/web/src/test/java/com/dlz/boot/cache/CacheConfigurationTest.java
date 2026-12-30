package com.dlz.boot.cache;

import com.dlz.kit.cache.CacheUtil;
import com.dlz.kit.cache.ICache;
import com.dlz.kit.cache.MemoryCache;
import com.dlz.kit.cache.redis.RedisCache;
import com.dlz.kit.redis.queue.RedisQueue;
import com.dlz.kit.redis.timer.RedisTimer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;

class CacheConfigurationTest {
    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(DlzCacheAutoConfiguration.class,
                    org.springframework.boot.autoconfigure.aop.AopAutoConfiguration.class));

    @Test
    void defaultAndOverrides() {
        runner.run(ctx -> {
            assertThat(ctx).hasSingleBean(ICache.class).doesNotHaveBean(CacheAspect.class);
            assertThat(ctx.getBean(ICache.class)).isInstanceOf(MemoryCache.class);
        });
        ICache custom = new MemoryCache();
        runner.withPropertyValues("dlz.cache.type=redis").withBean(ICache.class, () -> custom)
                .run(ctx -> assertThat(ctx.getBean(ICache.class)).isSameAs(custom));
    }

    @Test
    void noSilentFallback() {
        runner.withPropertyValues("dlz.cache.type=redis")
                .run(ctx -> assertThat(ctx.getStartupFailure()).hasStackTraceContaining("dlz.cache.redis.host"));
        runner.withPropertyValues("dlz.cache.type=redis", "dlz.cache.redis.database=2", "dlz.redis.host=127.0.0.1")
                .run(ctx -> assertThat(ctx.getStartupFailure()).hasStackTraceContaining("dlz.cache.redis.host"));
        runner.withClassLoader(new FilteredClassLoader(RedisCache.class))
                .withPropertyValues("dlz.cache.type=redis")
                .run(ctx -> assertThat(ctx.getStartupFailure()).hasStackTraceContaining("dlz-redis"));
    }

    static class Lookup {
        private int calls;

        @CacheAnno(value = "lookup", key = "id")
        public String lookup(String id) { return id + (++calls); }

        @CacheEvictAnno(value = "lookup", key = "id")
        public void change(String id) {}
    }

    @Test
    void annotationCachesAndEvicts() {
        runner.withPropertyValues("dlz.cache.anno=true").withBean(Lookup.class).run(ctx -> {
            Lookup service = ctx.getBean(Lookup.class);
            assertThat(service.lookup("a")).isEqualTo("a1");
            assertThat(service.lookup("a")).isEqualTo("a1");
            service.change("a");
            assertThat(service.lookup("a")).isEqualTo("a2");
        });
    }

    @Test
    @EnabledIfSystemProperty(named = "dlz.test.redis.port", matches = "[0-9]+")
    void redisIsBoundAndReleased() {
        String prefix = UUID.randomUUID().toString();
        runner.withPropertyValues("dlz.cache.type=redis", "dlz.cache.redis.host=127.0.0.1",
                "dlz.cache.redis.port=" + System.getProperty("dlz.test.redis.port"),
                "dlz.cache.redis.prefix=" + prefix, "dlz.redis.host=127.0.0.1", "dlz.redis.port=0").run(ctx -> {
            ICache cache = ctx.getBean(ICache.class);
            assertThat(cache).isInstanceOf(RedisCache.class);
            CacheUtil.put("sample", "key", "001");
            assertThat((String) cache.get("sample", "key", String.class)).isEqualTo("001");
            boolean legacyKey = ((RedisCache) cache).execute(j -> j.exists(prefix + ":sample:key"));
            assertThat(legacyKey).isTrue();
            cache.removeAll("sample");
        });
        assertThat(CacheUtil.getCache("sample")).isInstanceOf(MemoryCache.class);
    }

    @Test
    @EnabledIfSystemProperty(named = "dlz.test.redis.port", matches = "[0-9]+")
    void redisCacheOnlyUsesCommonSettingsWithoutQueue() {
        String prefix = UUID.randomUUID().toString();
        var app = runner.withPropertyValues("dlz.redis.host=127.0.0.1",
                "dlz.redis.port=" + System.getProperty("dlz.test.redis.port"), "dlz.redis.prefix=" + prefix);
        app.run(ctx -> assertThat(ctx.getBean(ICache.class)).isInstanceOf(MemoryCache.class));
        app.withPropertyValues("dlz.cache.type=redis", "dlz.cache.anno=true").withBean(Lookup.class)
                .run(ctx -> {
                    assertThat(ctx).hasNotFailed().doesNotHaveBean(RedisQueue.class).doesNotHaveBean(RedisTimer.class);
                    RedisCache cache = (RedisCache) ctx.getBean(ICache.class);
                    assertThat(CacheUtil.getCache("lookup")).isSameAs(cache);
                    Lookup service = ctx.getBean(Lookup.class);
                    assertThat(service.lookup("a")).isEqualTo("a1");
                    assertThat(service.lookup("a")).isEqualTo("a1");
                    String key = prefix + ".cache:lookup:a";
                    long ttl = cache.execute(j -> j.ttl(key));
                    assertThat(ttl).isPositive();
                    service.change("a");
                    boolean present = cache.execute(j -> j.exists(key));
                    assertThat(present).isFalse();
                });
    }
}

package com.dlz.boot.redis;

import com.dlz.boot.cache.DlzCacheAutoConfiguration;
import com.dlz.kit.cache.ICache;
import com.dlz.kit.cache.redis.RedisCache;
import com.dlz.kit.redis.JedisExecutor;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import com.dlz.kit.redis.key.IKeyMaker;
import com.dlz.kit.redis.key.RedisKeyMaker;
import com.dlz.kit.redis.queue.*;
import com.dlz.kit.redis.timer.ITimer;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import static org.assertj.core.api.Assertions.assertThat;

class RedisQueueIntegrationTest {
    interface Producer {
        @AnnoRedisQueueProvider("jobs")
        void send(List<Message> payload);

        @AnnoRedisQueueProvider(value = "jobs", delay = 1)
        String later(String id, List<Message> payload);
    }

    public static class Message {
        public String name;
    }

    @Component
    @AnnoRedisQueueConsumer(value = "jobs", num = 2)
    static class Handler extends ARedisQueueConsumer<List<Message>> {
        final LinkedBlockingQueue<String> results = new LinkedBlockingQueue<>();
        @Override
        public void doConsume(List<Message> items) {
            results.add(items.get(0).name);
        }
    }

    record Client(Producer producer) {}

    @Configuration(proxyBeanMethods = false)
    @EnableRedisQueue(providers = Producer.class)
    @Import({Handler.class, Client.class})
    static class App {}

    private final ApplicationContextRunner runner = new ApplicationContextRunner().withUserConfiguration(App.class);

    @Test
    void requiresConfiguredHostWhenEnabled() {
        runner.run(context -> assertThat(context.getStartupFailure()).hasRootCauseMessage(
                "dlz.redis.host is required for @EnableRedisQueue"));
    }

    @Test
    @EnabledIfSystemProperty(named = "dlz.test.redis.port", matches = "[0-9]+")
    void injectsProducerAndClosesPools() {
        String prefix = UUID.randomUUID().toString();
        var pools = new AtomicReference<RedisQueueAutoConfiguration.QueuePools>();
        var configured = runner.withBean(IKeyMaker.class, () -> new RedisKeyMaker(prefix))
                .withPropertyValues("dlz.redis.host=127.0.0.1", "dlz.redis.port=" + System.getProperty("dlz.test.redis.port"));
        configured.run(context -> {
            assertThat(context).hasNotFailed().hasSingleBean(Producer.class).hasSingleBean(IKeyMaker.class);
            pools.set(context.getBean(RedisQueueAutoConfiguration.QueuePools.class));
            var executor = context.getBean(JedisExecutor.class);
            assertThat(executor.getRedisKey("jobs")).isEqualTo(prefix + ":jobs");
            var lifecycle = context.getBean(RedisQueueLifecycle.class);
            lifecycle.stop();
            assertThat(pools.get().readers.getNumActive()).isZero();
            var item = new Message();
            item.name = "hello";
            context.getBean(Client.class).producer().send(List.of(item));
            long length = executor.execute(j -> j.llen(prefix + ":jobs"));
            assertThat(length).isOne();
            lifecycle.start();
            assertThat(context.getBean(Handler.class).results.poll(5, TimeUnit.SECONDS)).isEqualTo("hello");
        });
        assertThat(pools.get().readers.isClosed()).isTrue();
        assertThat(pools.get().writers.isClosed()).isTrue();
        configured.withPropertyValues("dlz.redis.queue.max-workers=1").run(context ->
                assertThat(context.getStartupFailure()).hasRootCauseMessage("Exceeded dlz.redis.queue.max-workers"));
    }

    @Test
    @EnabledIfSystemProperty(named = "dlz.test.redis.port", matches = "[0-9]+")
    void delayedProviderAndRestart() {
        String prefix = UUID.randomUUID().toString();
        var configured = runner.withPropertyValues("dlz.redis.host=127.0.0.1", "dlz.redis.prefix=" + prefix,
                "dlz.redis.port=" + System.getProperty("dlz.test.redis.port"), "dlz.redis.timer.interval=30ms");
        configured.run(context -> {
            var timer = context.getBean(ITimer.class);
            var message = new Message();
            message.name = "delayed";
            assertThat(context.getBean(Producer.class).later("job-1", List.of(message))).isEqualTo("job-1");
            var results = context.getBean(Handler.class).results;
            assertThat(results.poll(100, TimeUnit.MILLISECONDS)).isNull();
            assertThat(results.poll(5, TimeUnit.SECONDS)).isEqualTo("delayed");
            assertThat(timer.exists("jobs", "job-1")).isFalse();
            context.getBean(RedisQueueLifecycle.class).stop();
            message.name = "after restart";
            timer.schedule("jobs", "job-2", List.of(message), Instant.EPOCH);
        });
        configured.run(context -> {
            assertThat(context.getBean(Handler.class).results.poll(5, TimeUnit.SECONDS)).isEqualTo("after restart");
            assertThat(context.getBean(ITimer.class).exists("jobs", "job-2")).isFalse();
        });
    }

    @Test
    @EnabledIfSystemProperty(named = "dlz.test.redis.port", matches = "[0-9]+")
    void dispatchesExplicitQueuesWithoutLocalConsumers() {
        String prefix = UUID.randomUUID().toString();
        new ApplicationContextRunner().withUserConfiguration(DispatcherOnly.class)
                .withPropertyValues("dlz.redis.host=127.0.0.1", "dlz.redis.prefix=" + prefix,
                        "dlz.redis.port=" + System.getProperty("dlz.test.redis.port"),
                        "dlz.redis.timer.queues=remote", "dlz.redis.timer.interval=30ms")
                .run(context -> {
                    context.getBean(ITimer.class).delay("remote", "1", "ok", Duration.ZERO);
                    List<String> result = context.getBean(JedisExecutor.class)
                            .execute(j -> j.blpop(3, prefix + ":remote"));
                    assertThat(result).containsExactly(prefix + ":remote", "ok");
                });
    }

    @Configuration(proxyBeanMethods = false)
    @EnableRedisQueue
    static class DispatcherOnly {}

    @Test
    @EnabledIfSystemProperty(named = "dlz.test.redis.port", matches = "[0-9]+")
    void cacheSharesCommandPoolButNotQueueKeys() {
        String prefix = UUID.randomUUID().toString();
        new ApplicationContextRunner().withUserConfiguration(DispatcherOnly.class)
                .withConfiguration(AutoConfigurations.of(DlzCacheAutoConfiguration.class))
                .withPropertyValues("dlz.redis.host=127.0.0.1", "dlz.redis.prefix=" + prefix,
                        "dlz.redis.port=" + System.getProperty("dlz.test.redis.port"), "dlz.cache.type=redis")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    var pools = context.getBean(RedisQueueAutoConfiguration.QueuePools.class);
                    var cache = (RedisCache) context.getBean(ICache.class);
                    cache.execute(jedis -> {
                        assertThat(pools.writers.getNumActive()).isOne();
                        assertThat(pools.readers.getNumActive()).isZero();
                        return jedis.ping();
                    });
                    context.getBean(RedisQueue.class).send("orders:42", "queued");
                    cache.put("orders", "42", "paid", 60);
                    cache.removeAll("orders");
                    String value = cache.execute(jedis -> jedis.lpop(prefix + ":orders:42"));
                    assertThat(value).isEqualTo("queued");
                });
    }
}

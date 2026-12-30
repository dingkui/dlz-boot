package com.dlz.boot.redis;

import com.dlz.kit.redis.queue.*;
import com.dlz.kit.redis.timer.TimerDispatcher;
import java.util.LinkedHashSet;
import java.util.Set;
import org.springframework.aop.support.AopUtils;
import org.springframework.context.SmartLifecycle;
import org.springframework.core.GenericTypeResolver;
import org.springframework.core.ResolvableType;
import org.springframework.core.annotation.AnnotatedElementUtils;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

final class RedisQueueLifecycle implements SmartLifecycle {
    private final RedisQueue queue;
    private final int retries;
    private final List<Binding<?>> bindings = new ArrayList<>();
    private final List<RedisSubscription> active = new ArrayList<>();
    private final RedisQueueProperties.Timer timer;
    private final Set<String> scheduledQueues = new LinkedHashSet<>();
    private TimerDispatcher dispatcher;
    private volatile boolean running;

    private record Binding<T>(AnnoRedisQueueConsumer annotation, Type type, ARedisQueueConsumer<T> consumer) {
        private RedisSubscription start(RedisQueue queue, int retries) {
            return queue.<T>subscribe(annotation.value(), type, annotation.num(), retries, consumer::doConsume);
        }
    }

    RedisQueueLifecycle(RedisQueue queue, RedisQueueProperties settings, List<ARedisQueueConsumer<?>> consumers) {
        this.queue = queue;
        this.retries = settings.getQueue().getRetries();
        this.timer = settings.getTimer();
        scheduledQueues.addAll(timer.getQueues());
        long total = 0;
        for (var consumer : consumers) {
            Class<?> target = AopUtils.getTargetClass(consumer);
            var annotation = AnnotatedElementUtils.findMergedAnnotation(target, AnnoRedisQueueConsumer.class);
            var message = ResolvableType.forClass(target).as(ARedisQueueConsumer.class).getGeneric(0);
            if (annotation == null || annotation.value().isBlank() || annotation.num() < 1
                    || annotation.value().endsWith(":dead") || message.resolve() == null || message.hasUnresolvableGenerics()) {
                throw new IllegalArgumentException("Invalid @AnnoRedisQueueConsumer or message type on " + target);
            }
            scheduledQueues.add(annotation.value());
            total += annotation.num();
            bindings.add(new Binding<>(annotation, GenericTypeResolver.resolveType(message.getType(), target), consumer));
        }
        if (total > settings.getQueue().getMaxWorkers()) throw new IllegalArgumentException("Exceeded dlz.redis.queue.max-workers");
    }

    @Override
    public synchronized void start() {
        if (running) return;
        try {
            for (var binding : bindings) active.add(binding.start(queue, retries));
            if (timer.isEnabled() && !scheduledQueues.isEmpty()) {
                dispatcher = queue.timer().start(scheduledQueues, timer.getInterval(), timer.getBatchSize());
            }
            running = true;
        } catch (RuntimeException failure) {
            stop();
            throw failure;
        }
    }

    @Override
    public synchronized void stop() {
        if (dispatcher != null) {
            dispatcher.close();
            dispatcher = null;
        }
        active.forEach(RedisSubscription::requestStop);
        active.forEach(RedisSubscription::close);
        active.clear();
        running = false;
    }

    @Override
    public boolean isRunning() {
        return running;
    }
}

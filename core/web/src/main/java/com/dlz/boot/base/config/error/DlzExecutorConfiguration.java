package com.dlz.boot.base.config.error;

import com.dlz.boot.base.config.DlzRunnableWrapper;
import com.dlz.boot.base.api.WebFailure;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.task.TaskExecutorCustomizer;
import org.springframework.boot.task.TaskSchedulerCustomizer;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@Slf4j
@AutoConfiguration
public class DlzExecutorConfiguration {
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnProperty(prefix = "dlz.boot", name = "async-enabled", havingValue = "true")
    @EnableAsync
    @RequiredArgsConstructor
    static class AsyncTasks implements AsyncConfigurer {
        private final ApplicationEventPublisher events;

        @Bean
        TaskExecutorCustomizer dlzTaskDecorator() {
            return executor -> executor.setTaskDecorator(DlzRunnableWrapper::new);
        }

        @Override
        public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
            return (error, method, args) -> {
                log.error("Async task failed {}", method, error);
                events.publishEvent(new WebFailure(error, method.getName()));
            };
        }
    }

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnProperty(prefix = "dlz.boot", name = "scheduling-enabled", havingValue = "true")
    @EnableScheduling
    static class ScheduledTasks {
        @Bean
        TaskSchedulerCustomizer dlzSchedulerErrors(ApplicationEventPublisher events) {
            return scheduler -> scheduler.setErrorHandler(error -> {
                log.error("Scheduled task failed", error);
                events.publishEvent(new WebFailure(error, "scheduler"));
            });
        }
    }
}

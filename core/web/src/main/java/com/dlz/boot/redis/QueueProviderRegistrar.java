package com.dlz.boot.redis;

import com.dlz.kit.redis.queue.RedisQueue;
import org.springframework.beans.factory.FactoryBean;
import org.springframework.beans.factory.config.RuntimeBeanReference;
import org.springframework.beans.factory.support.*;
import org.springframework.context.annotation.ImportBeanDefinitionRegistrar;
import org.springframework.core.type.AnnotationMetadata;

public class QueueProviderRegistrar implements ImportBeanDefinitionRegistrar {
    @Override
    public void registerBeanDefinitions(AnnotationMetadata metadata, BeanDefinitionRegistry registry) {
        var attributes = metadata.getAnnotationAttributes(EnableRedisQueue.class.getName());
        for (Class<?> api : (Class<?>[]) attributes.get("providers")) {
            var definition = new RootBeanDefinition(ProviderFactory.class);
            definition.setAttribute(FactoryBean.OBJECT_TYPE_ATTRIBUTE, api);
            definition.getConstructorArgumentValues().addIndexedArgumentValue(0, api);
            definition.getConstructorArgumentValues().addIndexedArgumentValue(1, new RuntimeBeanReference(RedisQueue.class));
            registry.registerBeanDefinition(api.getName(), definition);
        }
    }

    public static final class ProviderFactory implements FactoryBean<Object> {
        private final Class<?> api;
        private final Object provider;

        public ProviderFactory(Class<?> api, RedisQueue queue) {
            this.api = api;
            this.provider = queue.provider(api);
        }

        public Object getObject() { return provider; }
        public Class<?> getObjectType() { return api; }
    }
}

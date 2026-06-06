package com.dlz.boot.base.jackson;

import com.dlz.kit.json.JSONMap;
import com.fasterxml.jackson.databind.Module;
import com.fasterxml.jackson.databind.module.SimpleModule;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class JSONMapJacksonConfiguration {
    @Bean(name = "jsonMapJacksonModule")
    @ConditionalOnMissingBean(name = "jsonMapJacksonModule")
    public Module jsonMapJacksonModule() {
        SimpleModule module = new SimpleModule();
        module.addDeserializer(JSONMap.class, new JSONMapDeserializer());
        return module;
    }

    /**
     * 大整数序列化为 String，避免前端精度丢失
     * 配置: dlz.boot.jackson.big-num-to-string=true/false
     */
    @Bean(name = "dlzNumberModule")
    @ConditionalOnMissingBean(name = "dlzNumberModule")
    public Module dlzNumberModule() {
        return DlzNumberModule.INSTANCE;
    }
}

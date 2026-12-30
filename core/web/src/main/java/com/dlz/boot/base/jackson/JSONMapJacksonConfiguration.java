package com.dlz.boot.base.jackson;

import com.dlz.kit.json.JSONMap;
import com.dlz.kit.util.tree.TreeBase;
import com.dlz.kit.util.tree.TreeComm;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.dlz.kit.json.jackson.JSONMapDeserializer;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.Module;
import java.util.Map;
import java.io.IOException;
import com.fasterxml.jackson.databind.module.SimpleModule;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

@org.springframework.context.annotation.Configuration(proxyBeanMethods = false)
public class JSONMapJacksonConfiguration {
    // Keep the original wire format without binding Kit's tree model to Jackson.
    abstract static class TreeMixin {
        @JsonSerialize(using = ToStringSerializer.class) abstract Object getId();
        @JsonSerialize(using = ToStringSerializer.class) abstract Object getParentId();
        @JsonInclude(JsonInclude.Include.NON_EMPTY) abstract java.util.List<?> getChildren();
        @JsonInclude(JsonInclude.Include.NON_EMPTY) abstract Boolean getHasChildren();
    }

    abstract static class TreeCommMixin extends TreeMixin {
        @JsonSerialize(using = ToStringSerializer.class) abstract Long getKey();
        @JsonSerialize(using = ToStringSerializer.class) abstract Long getValue();
    }

    @Bean(name = "jsonMapJacksonModule")
    @ConditionalOnMissingBean(name = "jsonMapJacksonModule")
    public Module jsonMapJacksonModule() {
        SimpleModule module = new SimpleModule();
        module.setMixInAnnotation(TreeBase.class, TreeMixin.class);
        module.setMixInAnnotation(TreeComm.class, TreeCommMixin.class);
        module.addDeserializer(JSONMap.class, new JSONMapDeserializer() {
            @Override
            public JSONMap deserialize(JsonParser parser, DeserializationContext context) throws IOException {
                if (parser.hasToken(JsonToken.START_OBJECT)) {
                    return new JSONMap(context.readValue(parser, Map.class));
                }
                // 保留旧客户端发送 JSON 字符串的用法。
                if (parser.hasToken(JsonToken.VALUE_STRING)) {
                    return super.deserialize(parser, context);
                }
                return (JSONMap) context.handleUnexpectedToken(JSONMap.class, parser);
            }
        });
        return module;
    }

    /**
     * 大整数序列化为 String，避免前端精度丢失
     * 配置: dlz.boot.jackson.big-num-to-string=true/false
     */
    @org.springframework.boot.autoconfigure.condition.ConditionalOnProperty(
            prefix = "dlz.boot.jackson", name = "big-num-to-string", havingValue = "true", matchIfMissing = true)
    @Bean(name = "dlzNumberModule")
    @ConditionalOnMissingBean(name = "dlzNumberModule")
    public Module dlzNumberModule() {
        return DlzNumberModule.INSTANCE;
    }
}

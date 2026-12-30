package com.dlz.boot.base.jackson;

import com.dlz.kit.json.JSONMap;
import com.dlz.kit.util.tree.TreeBase;
import com.dlz.kit.util.tree.TreeComm;
import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.core.JsonGenerator;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JacksonModule;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.annotation.JsonSerialize;
import tools.jackson.databind.module.SimpleModule;
import tools.jackson.databind.ser.jdk.NumberSerializer;
import tools.jackson.databind.ser.std.ToStringSerializer;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;
import java.util.Map;

/** Spring Boot 4 的 MVC 使用 Jackson 3。保留 Kit 的 JSONMap 和树节点响应格式。 */
@Configuration(proxyBeanMethods = false)
public class JSONMapJacksonConfiguration {
    abstract static class TreeMixin {
        @JsonSerialize(using = ToStringSerializer.class) abstract Object getId();
        @JsonSerialize(using = ToStringSerializer.class) abstract Object getParentId();
        @JsonInclude(JsonInclude.Include.NON_EMPTY) abstract List<?> getChildren();
        @JsonInclude(JsonInclude.Include.NON_EMPTY) abstract Boolean getHasChildren();
    }

    abstract static class TreeCommMixin extends TreeMixin {
        @JsonSerialize(using = ToStringSerializer.class) abstract Long getKey();
        @JsonSerialize(using = ToStringSerializer.class) abstract Long getValue();
    }

    @Bean
    @ConditionalOnMissingBean(name = "jsonMapJacksonModule")
    public JacksonModule jsonMapJacksonModule() {
        SimpleModule module = new SimpleModule("dlz-json-map");
        module.setMixInAnnotation(TreeBase.class, TreeMixin.class);
        module.setMixInAnnotation(TreeComm.class, TreeCommMixin.class);
        module.addDeserializer(JSONMap.class, new ValueDeserializer<JSONMap>() {
            @Override
            public JSONMap deserialize(JsonParser parser, DeserializationContext context) {
                if (parser.hasToken(JsonToken.START_OBJECT)) {
                    return new JSONMap(context.readValue(parser, Map.class));
                }
                if (parser.hasToken(JsonToken.VALUE_STRING)) {
                    String json = parser.getString();
                    return json.isEmpty() ? null : new JSONMap(json);
                }
                return (JSONMap) context.handleUnexpectedToken(JSONMap.class, parser);
            }
        });
        return module;
    }

    @Bean
    @ConditionalOnMissingBean(name = "dlzNumberModule")
    @ConditionalOnProperty(prefix = "dlz.boot.jackson", name = "big-num-to-string", havingValue = "true", matchIfMissing = true)
    public JacksonModule dlzNumberModule() {
        NumberSerializer numbers = new NumberSerializer(Number.class) {
            @Override
            public void serialize(Number value, JsonGenerator gen, SerializationContext context) {
                if (BigNumberSerializer.exceedsSafeInteger(value)) {
                    gen.writeString(value.toString());
                } else {
                    super.serialize(value, gen, context);
                }
            }
        };
        SimpleModule module = new SimpleModule("dlz-numbers");
        module.addSerializer(Long.class, numbers);
        module.addSerializer(Long.TYPE, numbers);
        module.addSerializer(BigInteger.class, numbers);
        module.addSerializer(BigDecimal.class, ToStringSerializer.instance);
        return module;
    }
}

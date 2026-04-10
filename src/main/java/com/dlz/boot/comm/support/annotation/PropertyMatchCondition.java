package com.dlz.boot.comm.support.annotation;

import com.dlz.comm.json.JSONMap;
import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;
import org.springframework.util.Assert;

public class PropertyMatchCondition implements Condition {
    @Override
    public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
        JSONMap allAnnotationAttributes = new JSONMap(metadata.getAllAnnotationAttributes(ConditionalOnPropertyMatch.class.getName()));
        String name = allAnnotationAttributes.getStr("value[0][0]");

        String[] matchs = allAnnotationAttributes.getArray("matchs[0]",String.class);
        Assert.state(matchs.length > 0, "The matchs attribute is must be a set");

        String defaultValue = allAnnotationAttributes.getStr("defaultValue[0]");
        String value = context.getEnvironment().getProperty(name,String.class,defaultValue);

        for (String match : matchs){
            if("false".equals(value)||"true".equals(value)){
                match = match.replaceAll("^([!]?)(?i)OFF$","$1false").replaceAll("^([!]?)(?i)ON$","$1true");
            }
            if(match.startsWith("!")){
                if(!match.substring(1).equals(value)){
                    return true;
                }
            }else if (match.equals(value)) {
                return true;
            }
        }
        return false;
    }
}

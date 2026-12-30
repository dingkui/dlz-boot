package com.dlz.boot.base.log.config;

import com.dlz.boot.base.launch.ServerInfo;
import com.dlz.boot.base.log.event.ApiLogPublisher;
import com.dlz.boot.base.log.event.UsualLogPublisher;
import com.dlz.boot.base.log.event.ErrorLogPublisher;
import com.dlz.boot.base.log.aspect.ApiLogAspect;
import com.dlz.boot.base.config.filter.TraceFilter;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

@AutoConfiguration
@EnableAspectJAutoProxy
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@EnableConfigurationProperties(DlzLogProperties.class)
@Import({ServerInfo.class, ApiLogPublisher.class, ErrorLogPublisher.class, UsualLogPublisher.class, ApiLogAspect.class})
public class DlzLogToolAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean
    public TraceFilter traceFilter() {
        return new TraceFilter();
    }
}

package com.dlz.boot.base.log.db;

import com.dlz.boot.base.log.event.ApiLogListener;
import com.dlz.boot.base.log.event.UsualLogListener;
import com.dlz.boot.base.log.event.ErrorLogListener;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@ConditionalOnClass(name = {"com.dlz.db.DB", "org.springframework.jdbc.core.JdbcTemplate"})
@ConditionalOnProperty(prefix = "dlz.boot.log", name = "db-enabled", havingValue = "true")
public class DlzLogDbAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean
    public UsualLogListener usualLogListener() {
        return new UsualLogListener();
    }

    @Bean
    @ConditionalOnMissingBean
    public ApiLogListener apiLogListener() {
        return new ApiLogListener();
    }

    @Bean
    @ConditionalOnMissingBean
    public ErrorLogListener errorLogListener() {
        return new ErrorLogListener();
    }
}

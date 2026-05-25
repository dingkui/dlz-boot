package com.dlz.boot.base.config;

import com.dlz.db.spring.config.SpringDlzDbConfig;
import com.dlz.db.spring.config.SpringDlzDbProperties;
import com.dlz.spring.config.DlzFwConfig;
import com.dlz.spring.holder.SpringHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author: dk
 * @date: 2020-10-15
 */
@Slf4j
@Configuration
@EnableConfigurationProperties({SpringDlzDbProperties.class})
public class DlzSpringConfigs extends DlzFwConfig {


}

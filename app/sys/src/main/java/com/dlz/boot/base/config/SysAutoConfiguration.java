package com.dlz.boot.base.config;

import com.dlz.db.core.DlzDbProperties;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.FullyQualifiedAnnotationBeanNameGenerator;
import org.springframework.context.annotation.Bean;
import org.springframework.beans.factory.config.BeanPostProcessor;
import java.util.ArrayList;

@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@org.springframework.context.annotation.Import(com.dlz.boot.base.util.text.MessageUtils.class)
// 代码管理只能由带鉴权和开关条件的 CodeAutoConfiguration 显式导入。
@ComponentScan(basePackages = "com.dlz.boot.app.sys", nameGenerator = FullyQualifiedAnnotationBeanNameGenerator.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.REGEX, pattern = "com\\.dlz\\.boot\\.app\\.sys\\.ge\\.code\\..*"))
public class SysAutoConfiguration {
    /** 保留应用已有的 SQL 路径，加入系统模块的命名 SQL。 */
    @Bean
    static BeanPostProcessor systemSqlResources() {
        return new BeanPostProcessor() {
            @Override
            public Object postProcessAfterInitialization(Object bean, String name) {
                if (bean instanceof DlzDbProperties db && !db.getSqllist().contains("sys/*")) {
                    var paths = new ArrayList<>(db.getSqllist());
                    paths.add("sys/*");
                    db.setSqllist(paths);
                }
                return bean;
            }
        };
    }
}

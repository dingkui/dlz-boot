package com.dlz.boot;

import com.dlz.boot.base.launch.DlzApplication;
import com.dlz.kit.util.id.TraceUtil;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;


/**
 * 启动器
 *
 * @author Chill
 */
@EnableScheduling
@SpringBootApplication
//@ConfigurationPropertiesScan //更新 yml 配置帮助
@ComponentScan(basePackages = {"com.dlz.boot","com.dlz.spring"})
public class DemoApplication implements InitializingBean {
	public static ConfigurableApplicationContext context;
	public static void main(String[] args) {
		TraceUtil.setTraceId();
        context = DlzApplication.run("demo", DemoApplication.class, args);
	}

    @Override
    public void afterPropertiesSet() throws Exception {
        System.out.println(1111);
    }
}


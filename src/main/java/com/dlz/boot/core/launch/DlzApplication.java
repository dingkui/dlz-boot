package com.dlz.boot.core.launch;

import com.dlz.boot.comm.constant.Const;
import com.dlz.comm.consts.Charsets;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.*;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

/**
 * 项目启动器，搞定环境变量问题
 *
 * @author dk
 */
public class DlzApplication {

	/**
	 * Create an application context
	 * java -jar app.jar --spring.profiles.active=prod --server.port=2333
	 *
	 * @param appName application name
	 * @param source  The sources
	 * @return an application context created from the current state
	 */
	public static ConfigurableApplicationContext run(String appName, Class source, String... args) {
		SpringApplicationBuilder builder = createSpringApplicationBuilder(appName, source, args);
		return builder.run(args);
	}

	public static SpringApplicationBuilder createSpringApplicationBuilder(String appName, Class source, String... args) {
		Assert.hasText(appName, "[appName]服务名不能为空");
		// 读取环境变量，使用spring boot的规则
		ConfigurableEnvironment environment = new StandardEnvironment();
		MutablePropertySources propertySources = environment.getPropertySources();
		propertySources.addFirst(new SimpleCommandLinePropertySource(args));
		propertySources.addLast(new MapPropertySource(StandardEnvironment.SYSTEM_PROPERTIES_PROPERTY_SOURCE_NAME, environment.getSystemProperties()));
		propertySources.addLast(new SystemEnvironmentPropertySource(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME, environment.getSystemEnvironment()));
		// 获取配置的环境变量
		String[] activeProfiles = environment.getActiveProfiles();
		// 判断环境:dev、test、prod
		List<String> profiles = Arrays.asList(activeProfiles);
		// 预设的环境
		List<String> presetProfiles = new ArrayList<>(Arrays.asList(Const.Profile.DEV_CODE, Const.Profile.TEST_CODE, Const.Profile.PROD_CODE));
		// 交集
		presetProfiles.retainAll(profiles);
		// 当前使用
		List<String> activeProfileList = new ArrayList<>(profiles);
		SpringApplicationBuilder builder = new SpringApplicationBuilder(source);
		String profile;

		if (activeProfileList.isEmpty()) {
			// 默认dev开发
			profile = Const.Profile.DEV_CODE;
//			activeProfileList.add(profile);
//			builder.profiles(profile);
		} else if (activeProfileList.size() == 1) {
			profile = activeProfileList.get(0);
		} else {
			// 同时存在dev、test、prod环境时
			throw new RuntimeException("同时存在环境变量:[" + StringUtils.arrayToCommaDelimitedString(activeProfiles) + "]");
		}
		// 获取 application.yml 中的配置
		String argAppName = environment.getProperty("spring.application.name");
		String runAppName = argAppName == null ? appName : argAppName;
		
		// 根据配置决定是否启用swagger
		List<String> configProfiles = new ArrayList<>(Arrays.asList("db","dlzboot","dlzfw","server"));
		String swaggerEnable = environment.getProperty("dlz.boot.swagger.enable", "true");
		if (Boolean.parseBoolean(swaggerEnable)) {
			configProfiles.add("swagger");
		}
        configProfiles.add(runAppName);
        configProfiles.add(profile);
        final String[] array = configProfiles.toArray(new String[0]);
        builder.profiles(array);
		Properties props = System.getProperties();
		props.setProperty("spring.application.name", runAppName);
		props.setProperty("spring.profiles.active", profile);
		props.setProperty("file.encoding", Charsets.UTF_8_NAME);

		ResourcePatternResolver resourcePatternResolver = new PathMatchingResourcePatternResolver();
		try {
			String profileLogConfigFile="classpath:log/logback-" + profile + ".xml";
			Resource[] rs = resourcePatternResolver.getResources(profileLogConfigFile);
			if(rs.length>0 && rs[0].exists()){
				props.setProperty("logging.config", profileLogConfigFile);
			}else{
				props.setProperty("logging.config", "classpath:log/logback-default.xml");
			}
		}catch (Exception e){
			props.setProperty("logging.config", "classpath:log/logback-default.xml");
		}
		setProperty(props, "spring.datasource.dynamic.enabled", "false");

//		// 加载自定义组件
//		List<LauncherService> launcherList = new ArrayList<>();
//		ServiceLoader.load(LauncherService.class).forEach(launcherList::add);
//		launcherList.stream().sorted(Comparator.comparing(LauncherService::getOrder)).collect(Collectors.toList())
//			.forEach(launcherService -> launcherService.launcher(builder, runAppName, profile, isLocalDev()));
		return builder;
	}
    public static void setProperty(Properties props, String key, String value) {
        if (StringUtils.isEmpty(props.getProperty(key))) {
            props.setProperty(key, value);
        }
    }
	/**
	 * 判断是否为本地开发环境
	 *
	 * @return boolean
	 */
	public static boolean isLocalDev() {
		String osName = System.getProperty("os.name");
		return StringUtils.hasText(osName) && !(Const.OS_NAME_LINUX.equalsIgnoreCase(osName));
	}

}

package com.dlz.boot.app.develop.support;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.config.TemplateType;
import com.baomidou.mybatisplus.generator.config.po.TableInfo;
import com.baomidou.mybatisplus.generator.config.rules.DateType;
import com.baomidou.mybatisplus.generator.config.rules.NamingStrategy;
import com.baomidou.mybatisplus.generator.engine.VelocityTemplateEngine;
import com.dlz.boot.base.util.function.Func;
import com.dlz.boot.base.util.text.StringUtil;
import com.dlz.kit.consts.Str;
import com.dlz.kit.util.ExceptionUtils;
import com.dlz.kit.util.StringUtils;
import com.dlz.kit.util.ValUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PropertiesLoaderUtils;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * 代码生成器配置类
 *
 * @author dk
 */
@Data
@Slf4j
public class DlzCodeGenerator {
	/**
	 * 代码模块名称
	 */
	private String codeName;
	/**
	 * 代码所在服务名
	 */
	private String serviceName = "dlz-service";
	/**
	 * 代码生成的包名
	 */
	private String packageName = "com.dlz.test";
	/**
	 * 代码后端生成的地址
	 */
	private String packageDir;
	/**
	 * 代码前端生成的地址
	 */
	private String packageWebDir;
	/**
	 * 需要去掉的表前缀
	 */
	private String[] tablePrefix = {"sys_"};
	/**
	 * 需要生成的表名(两者只能取其一)
	 */
	private String[] includeTables = {"sys_test"};
	/**
	 * 需要排除的表名(两者只能取其一)
	 */
	private String[] excludeTables = {};
	/**
	 * 是否包含基础业务字段
	 */
	private Boolean hasSuperEntity = Boolean.TRUE;
	/**
	 * 是否包含包装器
	 */
	private Boolean hasWrapper = Boolean.TRUE;
	/**
	 * 是否包含服务名
	 */
	private Boolean hasServiceName = Boolean.TRUE;
	/**
	 * 基础业务字段
	 */
	private String[] superEntityColumns = {"create_time", "create_user", "create_dept", "update_time", "update_user", "status", "is_deleted"};
	/**
	 * 租户字段
	 */
	private String tenantColumn = "tenant_id";
	/**
	 * 数据库驱动名
	 */
	private String driverName;
	/**
	 * 数据库链接地址
	 */
	private String url;
	/**
	 * 数据库用户名
	 */
	private String username;
	/**
	 * 数据库密码
	 */
	private String password;

	/**
	 * 代码生成执行
	 */
	public void run() {
		Properties props = getProperties();
		String url = ValUtil.toStr(this.url, props.getProperty("spring.datasource.url"));
		String username = ValUtil.toStr(this.username, props.getProperty("spring.datasource.username"));
		String password = ValUtil.toStr(this.password, props.getProperty("spring.datasource.password"));
		String servicePackage = serviceName.split("-").length > 1 ? serviceName.split("-")[1] : serviceName;

		Map<String, Object> customMap = new HashMap<>(11);
		customMap.put("codeName", codeName);
		customMap.put("serviceName", serviceName);
		customMap.put("servicePackage", servicePackage);
		customMap.put("servicePackageLowerCase", servicePackage.toLowerCase());
		customMap.put("tenantColumn", tenantColumn);
		customMap.put("hasWrapper", hasWrapper);
		customMap.put("hasServiceName", hasServiceName);
		customMap.put("swagger2", true);
		Map<String, String> customFile = new HashMap<>(15);
		customFile.put("menu.sql", "/templates/java/menu.sql.vm");
		customFile.put("entityVO.java", "/templates/java/entityVO.java.vm");
		customFile.put("entityDTO.java", "/templates/java/entityDTO.java.vm");
		if (hasWrapper) {
			customFile.put("wrapper.java", "/templates/java/wrapper.java.vm");
		}
		if (!StringUtils.isBlank(packageWebDir)) {
            customFile.put("api.js", "/templates/avue/api.js.vm");
            customFile.put("crud.vue", "/templates/avue/crud.vue.vm");
		}

		FastAutoGenerator.create(url, username, password)
			.globalConfig(builder -> builder.author(props.getProperty("author")).dateType(DateType.TIME_PACK).enableSwagger().outputDir(getOutputDir()).disableOpenDir())
			.packageConfig(builder -> builder.parent(packageName).controller("controller").entity("entity").service("service").serviceImpl("service.impl").mapper("mapper").xml("mapper"))
			.strategyConfig(builder -> builder
				.addTablePrefix(tablePrefix)
				.addInclude(includeTables)
				.addExclude(excludeTables)
				.entityBuilder()
				.naming(NamingStrategy.underline_to_camel)
				.columnNaming(NamingStrategy.underline_to_camel)
				.enableLombok()
//				.superClass("com.dlz.boot.core.mp.base.BaseEntity")
//				.addSuperEntityColumns(superEntityColumns)
				.fileOverride()
				.serviceBuilder()
//				.superServiceClass("com.dlz.boot.core.mp.base.BaseService")
//				.superServiceImplClass("com.dlz.boot.core.mp.base.BaseServiceImpl")
				.formatServiceFileName("I%sService")
				.formatServiceImplFileName("%sServiceImpl")
				.fileOverride()
				.mapperBuilder()
				.enableMapperAnnotation()
				.enableBaseResultMap()
				.enableBaseColumnList()
				.formatMapperFileName("%sMapper")
				.formatXmlFileName("%sMapper")
				.fileOverride()
				.controllerBuilder()
				.superClass("com.dlz.boot.base.api.BaseController")
				.formatFileName("%sController")
				.enableRestStyle()
				.enableHyphenStyle()
				.fileOverride()
			)
			.templateConfig(builder -> builder
				.disable(TemplateType.ENTITY)
				.entity("/templates/java/entity.java.vm")
				.service("/templates/java/service.java.vm")
				.serviceImpl("/templates/java/serviceImpl.java.vm")
				.mapper("/templates/java/mapper.java.vm")
				.xml("/templates/java/mapper.xml.vm")
				.controller("/templates/java/controller.java.vm"))
			.injectionConfig(builder -> builder.beforeOutputFile(
					(tableInfo, objectMap) -> System.out.println("tableInfo: " + tableInfo.getEntityName() + " objectMap: " + objectMap.size())
				).customMap(customMap).customFile(customFile)
			)
			.templateEngine(new VelocityTemplateEngine() {
				@Override
				protected void outputCustomFile(Map<String, String> customFile, TableInfo tableInfo, Map<String, Object> objectMap) {
					String entityName = tableInfo.getEntityName();
					String entityNameLower = tableInfo.getEntityName().toLowerCase();

					customFile.forEach((key, value) -> {
						String outputPath = getPathInfo(OutputFile.other);
						objectMap.put("entityKey", entityNameLower);
						if (StringUtil.equals(key, "menu.sql")) {
							objectMap.put("menuId", IdWorker.getId());
							objectMap.put("addMenuId", IdWorker.getId());
							objectMap.put("editMenuId", IdWorker.getId());
							objectMap.put("removeMenuId", IdWorker.getId());
							objectMap.put("viewMenuId", IdWorker.getId());
							outputPath = getOutputDir() +  Str.SLASH + "sql" +  Str.SLASH + entityNameLower + ".menu.sql";
						}
						if (StringUtil.equals(key, "entityVO.java")) {
							outputPath = getOutputDir() +  Str.SLASH + packageName.replace( Str.DOT,  Str.SLASH) +  Str.SLASH + "vo" +  Str.SLASH + entityName + "VO" +  Str.DOT_JAVA;
						}

						if (StringUtil.equals(key, "entityDTO.java")) {
							outputPath = getOutputDir() +  Str.SLASH + packageName.replace( Str.DOT,  Str.SLASH) +  Str.SLASH + "dto" +  Str.SLASH + entityName + "DTO" +  Str.DOT_JAVA;
						}

						if (StringUtil.equals(key, "wrapper.java")) {
							outputPath = getOutputDir() +  Str.SLASH + packageName.replace( Str.DOT,  Str.SLASH) +  Str.SLASH + "wrapper" +  Str.SLASH + entityName + "Wrapper" +  Str.DOT_JAVA;
						}

						if (StringUtil.equals(key, "action.js")) {
							outputPath = getOutputWebDir() +  Str.SLASH + "actions" +  Str.SLASH + entityNameLower + ".js";
						}

						if (StringUtil.equals(key, "model.js")) {
							outputPath = getOutputWebDir() +  Str.SLASH + "models" +  Str.SLASH + entityNameLower + ".js";
						}

						if (StringUtil.equals(key, "service.js")) {
							outputPath = getOutputWebDir() +  Str.SLASH + "services" +  Str.SLASH + entityNameLower + ".js";
						}

						if (StringUtil.equals(key, "list.js")) {
							outputPath = getOutputWebDir() +  Str.SLASH + "pages" +  Str.SLASH + StringUtil.firstCharToUpper(servicePackage) +  Str.SLASH + entityName +  Str.SLASH + entityName + ".js";
						}

						if (StringUtil.equals(key, "add.js")) {
							outputPath = getOutputWebDir() +  Str.SLASH + "pages" +  Str.SLASH + StringUtil.firstCharToUpper(servicePackage) +  Str.SLASH + entityName +  Str.SLASH + entityName + "Add.js";
						}

						if (StringUtil.equals(key, "edit.js")) {
							outputPath = getOutputWebDir() +  Str.SLASH + "pages" +  Str.SLASH + StringUtil.firstCharToUpper(servicePackage) +  Str.SLASH + entityName +  Str.SLASH + entityName + "Edit.js";
						}

						if (StringUtil.equals(key, "view.js")) {
							outputPath = getOutputWebDir() +  Str.SLASH + "pages" +  Str.SLASH + StringUtil.firstCharToUpper(servicePackage) +  Str.SLASH + entityName +  Str.SLASH + entityName + "View.js";
						}

						if (StringUtil.equals(key, "api.js")) {
							outputPath = getOutputWebDir() +  Str.SLASH + "api" +  Str.SLASH + servicePackage.toLowerCase() +  Str.SLASH + entityNameLower + ".js";
						}

						if (StringUtil.equals(key, "crud.vue")) {
							outputPath = getOutputWebDir() +  Str.SLASH + "views" +  Str.SLASH + servicePackage.toLowerCase() +  Str.SLASH + entityNameLower + ".vue";
						}
						outputFile(new File(String.valueOf(outputPath)), objectMap, value, Boolean.TRUE);
					});
				}
			})
			.execute();
	}


	/**
	 * 获取配置文件
	 *
	 * @return 配置Props
	 */
	private Properties getProperties() {
		// 读取配置文件
		Resource resource = new ClassPathResource("/templates/code.properties");
		Properties props = new Properties();
		try {
			props = PropertiesLoaderUtils.loadProperties(resource);
		} catch (IOException e) {
			log.error(ExceptionUtils.getStackTrace(e));
		}
		return props;
	}

	/**
	 * 生成到项目中
	 *
	 * @return outputDir
	 */
	public String getOutputDir() {
		return (Func.isBlank(packageDir) ? System.getProperty("user.dir") : packageDir) + "/src/main/java";
	}

	/**
	 * 生成到Web项目中
	 *
	 * @return outputDir
	 */
	public String getOutputWebDir() {
		return (Func.isBlank(packageWebDir) ? System.getProperty("user.dir") : packageWebDir) + "/src";
	}

}

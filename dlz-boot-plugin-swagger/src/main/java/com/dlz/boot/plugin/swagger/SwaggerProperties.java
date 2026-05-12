package com.dlz.boot.plugin.swagger;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * SwaggerProperties
 *
 * @author dk
 */
@Data
@ConfigurationProperties("dlz.boot.swagger")
public class SwaggerProperties {
	/**
	 * 是否启用swagger
	 **/
	private boolean enable = true;
	/**
	 * swaggerDocket配置
	 **/
	private List<String> dockers= Arrays.asList("com.dlz.boot.app.demo.gen 自动生成api","com.dlz.boot.app.demo.ma 后台自定义api","com.dlz.boot.app.test.api 前端api");
	/**
	 * swagger会解析的包路径
	 **/
	private List<String> basePackages = new ArrayList<>(Collections.singletonList("com.dlz.boot"));
	/**
	 * swagger会解析的url规则
	 **/
	private List<String> basePath = new ArrayList<>();
	/**
	 * 在basePath基础上需要排除的url规则
	 **/
	private List<String> excludePath = new ArrayList<>();
	/**
	 * 标题
	 **/
	private String title = "接口文档系统";
	/**
	 * 描述
	 **/
	private String description = "接口文档系统";
	/**
	 * 版本
	 **/
	private String version = "1.0.0";
	/**
	 * 许可证
	 **/
	private String license = "Powered By dlz";
	/**
	 * 许可证URL
	 **/
	private String licenseUrl = "";
	/**
	 * 服务条款URL
	 **/
	private String termsOfServiceUrl = "";
	/**
	 * host信息
	 **/
	private String host = "";
	/**
	 * UI认证配置
	 */
	private Basic basic = new Basic();
	/**
	 * 联系人信息
	 */
	private Contact contact = new Contact();
	/**
	 * 全局统一鉴权配置
	 **/
	private Authorization authorization = new Authorization();
	/**
	 * 全局统一鉴权配置
	 **/
	private AuthorizationApiKey authorizationApiKey = new AuthorizationApiKey();
	/**
	 * 全局统一鉴权配置
	 **/
	private AuthorizationScope authorizationScope = new AuthorizationScope();

	@Data
	public static class AuthorizationApiKey {
		/**
		 * 参数名
		 */
		private String name = "";
		/**
		 * 参数值
		 */
		private String keyName = "";
		/**
		 * 参数作用域
		 */
		private String passAs = "";
	}
	@Data
	public static class AuthorizationScope {
		/**
		 * 鉴权策略名, 需要和ApiKey的name保持一致
		 */
		private String name = "";
		/**
		 * 作用域名称
		 */
		private String scope = "";
		/**
		 * 作用域描述
		 */
		private String description = "";
	}
	@Data
	public static class Authorization {
		/**
		 * 鉴权策略ID，需要和SecurityReferences ID保持一致
		 */
		private String name = "";

		/**
		 * 需要开启鉴权URL的正则
		 */
		private String authRegex = "^.*$";

		/**
		 * 鉴权作用域列表
		 */
		private List<AuthorizationScope> authorizationScopeList = new ArrayList<>();

		/**
		 * 鉴权请求头参数列表
		 */
		private List<AuthorizationApiKey> authorizationApiKeyList = new ArrayList<>();

		/**
		 * 接口匹配地址
		 */
		private List<String> tokenUrlList = new ArrayList<>();
	}
	/**
	 * 联系人信息
	 */
	@Data
	public static class Contact {
		/**
		 * 联系人
		 **/
		private String name = "dk";
		/**
		 * 联系人url
		 **/
		private String url = "";
		/**
		 * 联系人email
		 **/
		private String email = "59461202@qq.com";
	}
	/**
	 * swagger ui认证配置
	 */
	@Data
	public static class Basic {
		private boolean enable = false;
		private String username = "";
		private String password = "";
	}
}

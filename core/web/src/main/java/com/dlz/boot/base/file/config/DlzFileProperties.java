package com.dlz.boot.base.file.config;

import com.dlz.boot.base.util.net.PathUtil;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Arrays;
import java.util.List;

/**
 * DlzFileProperties
 *
 * @author dk
 */
@Getter
@Setter
@ConfigurationProperties("dlz.boot.file")
public class DlzFileProperties {
    /** 为原有静态文件工具从当前请求获取配置，避免引入 sys 和全局 Bean 容器。 */
    public static DlzFileProperties current() {
        var request = com.dlz.boot.base.util.net.WebUtil.getRequest();
        if (request != null) {
            var context = org.springframework.web.servlet.support.RequestContextUtils.findWebApplicationContext(request);
            if (context != null) {
                return context.getBean(DlzFileProperties.class);
            }
        }
        return new DlzFileProperties();
    }

	/**
	 * 远程上传模式
	 */
	private boolean remoteMode = false;

	/**
	 * 外网地址
	 */
	private String uploadDomain = "http://127.0.0.1:8999";

	/**
	 * 上传下载路径(物理路径)
	 */
	private String remotePath = System.getProperty("user.dir") + "/target/dlz";

	/**
	 * 上传路径(相对路径)
	 */
	private String uploadPath = "/upload";

	/**
	 * 下载路径
	 */
	private String downloadPath = "/download";

	/**
	 * 图片压缩
	 */
	private Boolean compress = false;

	/**
	 * 图片压缩比例
	 */
	private Double compressScale = 2.00;

	/**
	 * 图片缩放选择:true放大;false缩小
	 */
	private Boolean compressFlag = false;

	/**
	 * 项目物理路径
	 */
	private String realPath = System.getProperty("user.dir");

	/**
	 * 项目相对路径
	 */
	private String contextPath = "/";
	/**
	 * 本地绝对路径，用作静态资源访问，默认：jar包同级目录
	 */
	private String resourceRoot = PathUtil.getJarPath();
	/**
	 * springboot静态资源访问
	 **/
	private List<String> resources= Arrays.asList("/static/** classpath:/static/","/favicon.ico classpath:/static/favicon.ico");

	public String getUploadRealPath() {
		return (remoteMode ? remotePath : realPath) + uploadPath;
	}

	public String getUploadCtxPath() {
		return contextPath + uploadPath;
	}

}

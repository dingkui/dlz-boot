package com.dlz.boot.base.file;

import com.dlz.boot.base.file.config.DlzFileProperties;
import com.dlz.boot.base.file.util.DlzFileUtil;
import com.dlz.kit.util.DateUtil;
import com.dlz.spring.holder.SpringHolder;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

/**
 * 上传文件封装
 *
 * @author dk
 */
@Data
public class LocalFile {
	/**
	 * 上传文件在附件表中的id
	 */
	private Object fileId;

	/**
	 * 上传文件
	 */
	@JsonIgnore
	private MultipartFile file;

	/**
	 * 文件外网地址
	 */
	private String domainName;

	/**
	 * 上传分类文件夹
	 */
	private String dir;

	/**
	 * 上传物理路径
	 */
	private String uploadPath;

	/**
	 * 上传虚拟路径
	 */
	private String uploadVirtualPath;

	/**
	 * 文件名
	 */
	private String fileName;

	/**
	 * 真实文件名
	 */
	private String originalFileName;

	/**
	 * 文件配置
	 */
	private static DlzFileProperties fileProperties;

	private static DlzFileProperties getDlzFileProperties() {
		if (fileProperties == null) {
			fileProperties = SpringHolder.getBean(DlzFileProperties.class);
		}
		return fileProperties;
	}

	public LocalFile(MultipartFile file, String dir) {
		this.dir = dir;
		this.file = file;
		this.fileName = file.getName();
		this.originalFileName = file.getOriginalFilename();
		this.domainName = getDlzFileProperties().getUploadDomain();
		this.uploadPath = DlzFileUtil.formatUrl(File.separator + getDlzFileProperties().getUploadRealPath() + File.separator + dir + File.separator + DateUtil.DATE_MINI.formatNow() + File.separator + this.originalFileName);
		this.uploadVirtualPath = DlzFileUtil.formatUrl(getDlzFileProperties().getUploadCtxPath().replace(getDlzFileProperties().getContextPath(), "") + File.separator + dir + File.separator + DateUtil.DATE_MINI.formatNow() + File.separator + this.originalFileName);
	}

	public LocalFile(MultipartFile file, String dir, String uploadPath, String uploadVirtualPath) {
		this(file, dir);
		if (null != uploadPath) {
			this.uploadPath = DlzFileUtil.formatUrl(uploadPath);
			this.uploadVirtualPath = DlzFileUtil.formatUrl(uploadVirtualPath);
		}
	}

	/**
	 * 图片上传
	 */
	public void transfer() {
		transfer(getDlzFileProperties().getCompress());
	}

	/**
	 * 图片上传
	 *
	 * @param compress 是否压缩
	 */
	public void transfer(boolean compress) {
		IFileProxy fileFactory = FileProxyManager.me().getDefaultFileProxyFactory();
		this.transfer(fileFactory, compress);
	}

	/**
	 * 图片上传
	 *
	 * @param fileFactory 文件上传工厂类
	 * @param compress    是否压缩
	 */
	public void transfer(IFileProxy fileFactory, boolean compress) {
		try {
			File file = new File(uploadPath);

			if (null != fileFactory) {
				String[] path = fileFactory.path(file, dir);
				this.uploadPath = path[0];
				this.uploadVirtualPath = path[1];
				file = fileFactory.rename(file, path[0]);
			}

			File pfile = file.getParentFile();
			if (!pfile.exists()) {
				pfile.mkdirs();
			}

			this.file.transferTo(file);

			if (compress) {
				fileFactory.compress(this.uploadPath);
			}

		} catch (IllegalStateException | IOException e) {
			e.printStackTrace();
		}
	}

}

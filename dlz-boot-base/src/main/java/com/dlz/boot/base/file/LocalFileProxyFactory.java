package com.dlz.boot.base.file;

import com.dlz.boot.base.file.config.DlzFileProperties;
import com.dlz.boot.base.file.util.DlzFileUtil;
import com.dlz.boot.base.util.img.ImageUtil;
import com.dlz.kit.consts.Str;
import com.dlz.kit.util.DateUtil;
import com.dlz.spring.holder.SpringHolder;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;

/**
 * 文件代理类
 *
 * @author dk
 */
public class LocalFileProxyFactory implements IFileProxy {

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

	@Override
	public File rename(File f, String path) {
		File dest = new File(path);
		f.renameTo(dest);
		return dest;
	}

	@Override
	public String[] path(File f, String dir) {
		//避免网络延迟导致时间不同步
		long time = System.nanoTime();

		StringBuilder uploadPath = new StringBuilder()
			.append(getFileDir(dir, getDlzFileProperties().getUploadRealPath()))
			.append(time)
			.append(getFileExt(f.getName()));

		StringBuilder virtualPath = new StringBuilder()
			.append(getFileDir(dir, getDlzFileProperties().getUploadCtxPath()))
			.append(time)
			.append(getFileExt(f.getName()));

		return new String[]{DlzFileUtil.formatUrl(uploadPath.toString()), DlzFileUtil.formatUrl(virtualPath.toString())};
	}

	/**
	 * 获取文件后缀
	 *
	 * @param fileName 文件名
	 * @return 文件后缀
	 */
	public static String getFileExt(String fileName) {
		if (!fileName.contains( Str.DOT)) {
			return ".jpg";
		} else {
			return fileName.substring(fileName.lastIndexOf( Str.DOT));
		}
	}

	/**
	 * 获取文件保存地址
	 *
	 * @param dir     目录
	 * @param saveDir 保存目录
	 * @return 地址
	 */
	public static String getFileDir(String dir, String saveDir) {
		StringBuilder newFileDir = new StringBuilder();
		newFileDir.append(saveDir)
			.append(File.separator).append(dir).append(File.separator).append(DateUtil.DATE_MINI.formatNow())
			.append(File.separator);
		return newFileDir.toString();
	}


	/**
	 * 图片压缩
	 *
	 * @param path 文件地址
	 */
	@Override
	public void compress(String path) {
		try {
			ImageUtil.zoomScale(ImageUtil.readImage(path), new FileOutputStream(new File(path)), null, getDlzFileProperties().getCompressScale(), getDlzFileProperties().getCompressFlag());
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		}
	}

}

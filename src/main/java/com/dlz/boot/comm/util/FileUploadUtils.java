package com.dlz.boot.comm.util;

import com.dlz.boot.app.sys.system.cache.ParamCache;
import com.dlz.boot.comm.util.id.UuidUtil;
import com.dlz.comm.exception.BussinessException;
import com.dlz.comm.exception.ValidateException;
import com.dlz.comm.util.DateUtil;
import com.dlz.comm.util.ExceptionUtils;
import com.dlz.comm.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * 文件上传工具类
 *
 * @author mrp
 */
@Slf4j
public class FileUploadUtils {
	/**
	 * 默认大小 50M
	 */
	public static final long DEFAULT_MAX_SIZE = 50;
	public static final String DEFAULT_PREFIX = "default";

	/**
	 * 默认的文件名最大长度 100
	 */
	public static final int DEFAULT_FILE_NAME_LENGTH = 100;

	public static String getBaseDir() {
		return getBaseDir(null);
	}
	public static String getBaseDir(String prefix) {
		String str = ParamCache.getStr("file.upload.root", "d:\\qsm\\upload");
		if(prefix == null){
			return str;
		}
		return str+File.separatorChar+prefix;
	}
	/**
	 * 以默认配置进行文件上传
	 *
	 * @param file 上传的文件
	 * @return 文件名称
	 * @throws Exception
	 */
	public static final String upload(MultipartFile file,String prefix) throws IOException {
		return upload(getBaseDir(prefix), file, MimeTypeUtils.DEFAULT_ALLOWED_EXTENSION);
	}
	/**
	 * 以默认配置进行文件上传
	 *
	 * @param file 上传的文件
	 * @return 文件名称
	 * @throws Exception
	 */
	public static final String upload(MultipartFile file) throws IOException {
		return upload(getBaseDir(DEFAULT_PREFIX), file, MimeTypeUtils.DEFAULT_ALLOWED_EXTENSION);
	}

	/**
	 * 根据文件路径上传
	 *
	 * @param baseDir 相对应用的基目录
	 * @param file    上传的文件
	 * @return 文件名称
	 * @throws IOException
	 */
	public static final String upload(String baseDir, MultipartFile file) throws IOException {
		return upload(baseDir, file, MimeTypeUtils.DEFAULT_ALLOWED_EXTENSION);
	}


	/**
	 * 文件上传
	 *
	 * @param baseDir          相对应用的基目录
	 * @param file             上传的文件
	 * @param allowedExtension 上传文件类型
	 * @return 返回上传成功的文件名
	 * @throws IOException                          比如读写文件出错时
	 */
	public static final String upload(String baseDir, MultipartFile file, String[] allowedExtension)
		throws IOException{
		assertAllowed(file, allowedExtension);
		String fileName = extractFilename(file);
		File desc = new File(baseDir + File.separator + fileName);
		if (!desc.getParentFile().exists()) {
			desc.getParentFile().mkdirs();
		}
		file.transferTo(desc);
		return desc.getAbsolutePath().substring(getBaseDir().length()).replaceAll("\\\\","/");
	}

	public static final String extractFilename(MultipartFile file) {
		String extension = getExtension(file);
		return DateUtil.DATE_MINI.formatNow() + "/" + UuidUtil.generateShortUuid() + "." + extension;
	}

	/**
	 * 文件校验
	 * @param file 上传的文件
	 * @return
	 */
	public static final void assertAllowed(MultipartFile file, String[] allowedExtension){
		int fileNamelength = file.getOriginalFilename().length();
		if (fileNamelength > DEFAULT_FILE_NAME_LENGTH) {
			throw new ValidateException("上传文件名长度应小于"+DEFAULT_FILE_NAME_LENGTH);
		}

		long size = file.getSize();
		if (DEFAULT_MAX_SIZE != -1 && size > DEFAULT_MAX_SIZE*1024*1024) {
			throw new ValidateException("上传文件太大，文件应小于"+DEFAULT_MAX_SIZE+"m");
		}

		String extension = getExtension(file);
		if (allowedExtension != null && !isAllowedExtension(extension, allowedExtension)) {
			throw new BussinessException("上传文件格式不支持");
		}
	}

	/**
	 * 判断MIME类型是否是允许的MIME类型
	 *
	 * @param extension
	 * @param allowedExtension
	 * @return
	 */
	public static final boolean isAllowedExtension(String extension, String[] allowedExtension) {
		for (String str : allowedExtension) {
			if (str.equalsIgnoreCase(extension)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * 获取文件名的后缀
	 *
	 * @param file 表单文件
	 * @return 后缀名
	 */
	public static final String getExtension(MultipartFile file) {
		int beginIndex = file.getOriginalFilename().lastIndexOf(".");
		if(beginIndex>0 && beginIndex<file.getOriginalFilename().length()-1){
			return file.getOriginalFilename().substring(beginIndex+1);
		}
		return MimeTypeUtils.getExtension(file.getContentType());
	}


	/**
	 * 是否图片
	 *
	 * @param suffix
	 * @return
	 */
	public static final boolean isImage(String suffix) {
		for (String str : MimeTypeUtils.IMAGE_EXTENSION) {
			if (str.equalsIgnoreCase(suffix)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * 是否网络图片
	 *
	 * @param url
	 * @return
	 */
	public static final boolean isImageUrl(String url) {
		if (StringUtils.isEmpty(url) || !url.startsWith("http")) {
			return false;
		}
		String suffix = url.substring(url.lastIndexOf(".") + 1);
		if (isImage(suffix)) {
			return true;
		}
		return false;
	}

	public static boolean checkImageUrlExists(String url) {
		try {
			URL u = new URL(url);
			HttpURLConnection urlcon = (HttpURLConnection) u.openConnection();
			if (urlcon.getResponseCode() == 200) {
				return true;
			}
		} catch (Exception ex) {
		}
		return false;
	}

	public static final boolean isText(String suffix) {
		for (String str : MimeTypeUtils.TEXT_EXTENSION) {
			if (str.equalsIgnoreCase(suffix)) {
				return true;
			}
		}
		return false;
	}

	public static final boolean isVideo(String suffix) {
		for (String str : MimeTypeUtils.VIDEO_EXTENSION) {
			if (str.equalsIgnoreCase(suffix)) {
				return true;
			}
		}
		return false;
	}

	public static final boolean isAudio(String suffix) {
		for (String str : MimeTypeUtils.AUDIO_EXTENSION) {
			if (str.equalsIgnoreCase(suffix)) {
				return true;
			}
		}
		return false;
	}

	public static final boolean isZip(String suffix) {
		for (String str : MimeTypeUtils.ZIP_EXTENSION) {
			if (str.equalsIgnoreCase(suffix)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * 获取图片宽度
	 *
	 * @param file 图片文件
	 * @return 宽度
	 */
	public static int getImgWidth(MultipartFile file) {
		String suffix = getExtension(file);
		if (!isImage(suffix)) {
			return 0;
		}
		BufferedImage src = null;
		int ret = -1;
		try {
			src = javax.imageio.ImageIO.read(file.getInputStream());
			ret = src.getWidth(null); // 得到源图宽
		} catch (Exception e) {
			log.error(ExceptionUtils.getStackTrace(e));
		}
		return ret;
	}


	/**
	 * 获取图片高度
	 *
	 * @param file 图片文件
	 * @return 高度
	 */
	public static int getImgHeight(MultipartFile file) {
		String suffix = getExtension(file);
		if (!isImage(suffix)) {
			return 0;
		}
		BufferedImage src = null;
		int ret = -1;
		try {
			src = javax.imageio.ImageIO.read(file.getInputStream());
			ret = src.getHeight(null); // 得到源图高
		} catch (Exception e) {
			log.error(ExceptionUtils.getStackTrace(e));
		}
		return ret;
	}
}

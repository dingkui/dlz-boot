package com.dlz.boot.app.comm.util;

import cn.hutool.extra.ftp.Ftp;
import com.dlz.boot.app.sys.system.cache.ParamCache;
import com.dlz.kit.json.JSONMap;
import com.dlz.kit.util.ExceptionUtils;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.InputStream;

@Slf4j
public class FtpUtil{
	private static String host;
	private static int port;
	private static String user;
	private static String pass;
	private static String root;
	private static String path;

	private static void init(){
		if(root == null){
			JSONMap ftpSetting = ParamCache.getMap("ftp.setting");
//			ftp = new Ftp(ftpSetting.getStr("host"), ftpSetting.getInt("port"), ftpSetting.getStr("user"), ftpSetting.getStr("pass"));
			path = ftpSetting.getStr("path");
			host = ftpSetting.getStr("host");
			port = ftpSetting.getInt("port");
			user = ftpSetting.getStr("user");
			pass = ftpSetting.getStr("pass");
			root = ftpSetting.getStr("root");
		}
	}
	public static String uploadToHttp(String filePath, String fileName, InputStream fileStream){
		Ftp ftp = null;
		init();
		try {
			ftp=new Ftp(host,port,user, pass);
			ftp.upload("/data"+root+filePath,fileName, fileStream);
		}finally {
			try {
				if(ftp!=null){
					ftp.close();
				}
			} catch (IOException e) {
				log.error(ExceptionUtils.getStackTrace(e));
			}
		}
		return path+filePath+"/"+fileName;
	}
}

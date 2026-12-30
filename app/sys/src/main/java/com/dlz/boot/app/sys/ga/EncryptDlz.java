package com.dlz.boot.app.sys.ga;

import java.nio.charset.StandardCharsets;
import com.dlz.kit.util.DateUtil;
import com.dlz.kit.util.encry.Base64;
import com.dlz.kit.util.encry.ByteUtil;
import com.dlz.kit.util.encry.Md5Util;
import lombok.extern.slf4j.Slf4j;

import java.util.Date;
import java.util.Random;

/**
 * 加密工具
 * @author dk 2017-06-20
 */
@Slf4j
public class EncryptDlz {
	/**
	 * 使用XOR加密字符串
	 * @return 加密后的字节数组
	 */
	private static byte[] xorByKey(byte[] input,byte[] KEY) {
		byte[] encryptedBytes = new byte[input.length];
		for (int i = 0; i < input.length; i++) {
			if(KEY.length>input.length){
				int inputByte = input[i];
				for (int j = 0; j < KEY.length-input.length; j++) {
					inputByte = inputByte ^ KEY[i % KEY.length+j];
				}
				encryptedBytes[i] = (byte) inputByte;
			}else{
				encryptedBytes[i] = (byte) (input[i] ^ KEY[i % KEY.length]);
			}
		}
		return encryptedBytes;
	}
	public static String decryAsString(String input, String key) {
		byte[] decry = decry(input, key);
		if(decry != null){
			return ByteUtil.getStr(decry);
		}
		return null;
	}

	public static byte[] decry(String input, String key) {
		String result = decryPos(input).replaceAll("\\.$","").replaceAll("_","=");
		String base64str= result;

		int hasPass = result.indexOf("|");
		if(hasPass>-1){
			if(key==null){
				log.warn("解密失败，未输入key");
				return null;
			}
			String KEY= Md5Util.md5(key+result.substring(0,4));
			String checkPass = Md5Util.md5(KEY).substring(0, 8);
			if(!checkPass.equals(result.substring(4,12))){
				log.warn("解密失败，key错误：checkPass="+checkPass+" key4check："+ result.substring(4,12));
				return null;
			}
			String expiryTimeStr= result.substring(12,hasPass);
			if(expiryTimeStr.length()>0){
				long expiry = Long.valueOf(new String(xorByKey(Base64.decode(expiryTimeStr),checkPass.getBytes(StandardCharsets.UTF_8))))*1000;
				if(expiry < System.currentTimeMillis()){
					log.warn("解密失败，过期失效："+key+" 有效期："+ DateUtil.getDateTimeStr(new Date(expiry))+" "+input);
					return null;
				}
			}

			base64str= result.substring(hasPass+1);
			byte[] bytes = Base64.decode(base64str);
			return xorByKey(bytes,KEY.getBytes(StandardCharsets.UTF_8));
		}
		if(key!=null){
			log.warn("解密失败，无效的输入信息："+input);
			return null;
		}

		return Base64.decode(base64str);
	}
	public static byte[] decryWithOutTime(String input, String key) {
		String result = decryPos(input).replaceAll("\\.$","").replaceAll("_","=");
		String base64str= result;

		int hasPass = result.indexOf("|");
		if(hasPass>-1){
			if(key==null){
				log.warn("解密失败，未输入key");
				return null;
			}
			String KEY= Md5Util.md5(key+result.substring(0,4));
			String checkPass = Md5Util.md5(KEY).substring(0, 8);
			if(!checkPass.equals(result.substring(4,12))){
				log.warn("解密失败，key错误：checkPass="+checkPass+" key4check："+ result.substring(4,12));
				return null;
			}
			String expiryTimeStr= result.substring(12,hasPass);
			if(expiryTimeStr.length()>0){
				String t = new String(xorByKey(Base64.decode(expiryTimeStr), checkPass.getBytes(StandardCharsets.UTF_8)));
				long expiry = Long.valueOf(t)*1000;
				log.info("有效期："+ DateUtil.getDateTimeStr(new Date(expiry)));
			}
			base64str= result.substring(hasPass+1);
			byte[] bytes = Base64.decode(base64str);
			return xorByKey(bytes,KEY.getBytes(StandardCharsets.UTF_8));
		}

		return Base64.decode(base64str);
	}

	/**
	 * 取得加密质数
	 * @param l
	 * @return
	 */
	private static int getZs(int l){
		int e=1;
		if(l>14){
			e=7;
		}else if(l>10){
			e=5;
		}else if(l>6){
			e=3;
		}else if(l>=2){
			e=2;
		}
		return e;
	}

	/**
	 * 使用XOR解密字符串
	 * @return 解密后的字符串
	 */
	public static String encry(byte[] inputBytes, String key,int expiry) {
		//取得随机数,每次加密时，随机数的长度为1-5位
		String[] prifixs = new String[]{"","",""};
		if(key!=null){
			prifixs[0] = (1000+new Random().nextInt(1000))+"";
			String KEY=Md5Util.md5(key+prifixs[0]);
			prifixs[1] = Md5Util.md5(KEY).substring(0,8);
			inputBytes = xorByKey(inputBytes, KEY.getBytes(StandardCharsets.UTF_8));
			if(expiry>0){
				long value = System.currentTimeMillis()/1000+expiry;
				prifixs[2] = Base64.encode2Str(xorByKey(String.valueOf(value).getBytes(StandardCharsets.UTF_8),prifixs[1].getBytes(StandardCharsets.UTF_8)));
			}
		}
		String base64str = new String(Base64.encode(inputBytes));
		if(key!=null){
			base64str=prifixs[0]+prifixs[1]+prifixs[2]+"|"+base64str;
		}
		return encryPos(base64str).replaceAll("=","_");
	}
	public static String encryPos(String input){
		int len=input.length();
		int e=getZs(len);
		if(len%e==0){
			input+=".";
			len++;
		}
		int i=len;
		char[] output = new char[len];
		int ind=1+i*e;
		while(i-->0 ) {
			ind-=e;
			int index=ind;
			while(index>=len){
				index-=len;
			}
			output[len-i-1]=input.charAt(index);
		}
		return e+new String(output);
	}
	public static String decryPos(String input){
		int l=input.length()-1,i=l;
		int e=Integer.parseInt(input.substring(0,1));
		char[] output = new char[l];
		int ind=1+i*e;
		while(i-->0 ) {
			ind-=e;
			int index=ind;
			while(index>=l){
				index-=l;
			}
			output[index]=input.charAt(l-i);
		}
		return new String(output).replaceAll("\\.","");
	}

	/**
	 * 使用XOR加字符串
	 * @return 解密后的字符串
	 */
	public static String encry(String input, String key,int expiry) {
		return encry(input.getBytes(StandardCharsets.UTF_8),key,expiry);
	}

	public static void main(String[] args) {
		String s = "7ERWUcfAQ1aKnNLWgUgNgFrV39Oc0ZOXzFdWUcvRyVGWHY2aTAdAg48DkhdK1psfk91bRMUSSVbKlUsXClYKgZqAW0Yb24hWFNDA3o/fi5WBBRAUhlIEhQWWEUEW1cTTRNCb2cQFlBcwx3ABFXY1sVDlY4SXwdKkoxWVxGKVgWWQ50LxZrQC8KCA1HM1Qse1YdDzZSMwQMYz9YPkx9G2lRYFp3cwJCWFc/WRsAL04tUCkwGUJLSldSTgZRG1EWDEoYURVAAe1GQhHQwRCVEFNRxxIFAwtAiVDOnkhWTMyBkk+C1ZcMwZlXl11flY7VSNIM3U5eRxUEwcHXA8XfGQYAFxZBUkxAyUaUgk0aCNCBwhLYwUwW3ZZAhwGWksbWTlDRRNgWEccVB44w1bC0x9EFFOWCZxKXkEVV40KwJtTgwOendqUFwjblgtFRYDKlEXdT99KVVWCUBZRHhMZi5Cc0gvWgoZK2ktWDgCLVIqEWtdNV95fUpoBi5SGxVFDE4JX0dCHEdKXlpSGMTB9_EWhU8NVkVf1RrJ1t/JFZNCz95cHx6flJWSBZIVgAjdgREPA9DWXxXVV89akt5EVw3WypCFVQoXihCKxZ4Rg5RdVxbI2UebUE4El12Dm4TRwMfA1RSDFROUh0JEwhDVw_UQa_Ag8cAFlTBD8TSH9QTQw3GEY4FAlBDlcaYiZYBgRpGnJeYQtWaw0ZcU4HWS4eJw4wWAwyBE08A29fGi5ib3xQVg0VVS4KDmAoXQojDgRPUBdVT1IaRxpRFlIaXgNUHVp|g588BxWQSVyVmx0DS8me15zLU4nXDByKhxvRWxVTHc5cHA2PUMiWCRDLVcRZDVGEgVXWSQUe3ZbMFUdf1E6CC5QCQgpYTwHBF5sUHUZTHNQejdVUkRIH0dREl0nWx9SCUEEHAQ97";
		String key="e0bde6d0d976123d5c2f920d4ef870e0";
		byte[] decry = decryWithOutTime(s, key);
		if(decry != null){
			System.out.println(ByteUtil.getStr(decry));
		}

		System.out.println(DateUtil.getDateTimeStr(new Date(1710910439482l-188681)));
	}
}

package com.dlz.boot.base.util.text;

import com.dlz.kit.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Fz
 * @date 2022/12/30 11:21
 */
public class FzUtils {

	/**
	 * @param oldlist 旧集合
	 * @param num     数量
	 * @return 新集合
	 */
	public static List<List<Object>> listSplit(List<Object> oldlist, int num) {
		List<List<Object>> newList = new ArrayList<>();
		if (oldlist.size() < 1 || num < 1 || oldlist.size() <= num) {
			newList.add(oldlist);
			return newList;
		}
		List<Object> list = new ArrayList<>();
		for (Object s : oldlist) {
			list.add(s);
			if (list.size() >= 1000) {
				newList.add(list);
				list = new ArrayList<>();
			}
		}
		if (list.size() > 0) {
			newList.add(list);
		}
		return newList;
	}

	/**
	 * 解析url参数
	 *
	 * @param url 传入的url
	 * @return
	 */
	public static Map<String, String> urlParam(String url) {
		Map<String, String> map = new HashMap<>();
		if (StringUtils.isNotEmpty(url)) {
			//基础url
			String baseUrl;
			int i = url.indexOf("?");
			if (i > 0) {
				baseUrl = url.substring(0, i);
				String par = url.substring(i + 1);
				String[] strings = par.split("&");
				for (String ss : strings) {
					if (StringUtils.isNotEmpty(ss)) {
						int j = ss.indexOf("=");
						if (j > 0) {
							map.put(ss.substring(0, j), ss.substring(j + 1));
						}
					}
				}
			} else {
				baseUrl = "";
			}
		}
		return map;
	}

}

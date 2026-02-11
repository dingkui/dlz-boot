package com.dlz.boot.app.sys.ga;

import com.dlz.boot.app.sys.ga.config.GaProperties;
import com.dlz.boot.app.sys.ga.dto.ApiDto;
import com.dlz.boot.app.sys.ga.dto.HttpDto;
import com.dlz.boot.app.sys.ga.http.ResHandler;
import com.dlz.comm.exception.SystemException;
import com.dlz.comm.exception.ValidateException;
import com.dlz.comm.json.JSONMap;
import com.dlz.comm.util.*;
import com.dlz.comm.util.encry.ByteUtil;
import com.dlz.comm.util.encry.TraceUtil;
import com.dlz.comm.util.web.HttpEnum;
import com.dlz.comm.util.web.HttpRequestParam;
import com.dlz.comm.util.web.HttpUtil;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import java.util.Random;


@Slf4j
public class Ga {
	private final ResHandler handler;
	public static Ga ga;

	public Ga() {
		this.handler = new ResHandler();
		ga=this;
	}

	/**
	 * 设置跨域信息
	 *
	 * @return
	 */
	public void setCors(HttpServletResponse response) {
		//		// 设置允许跨域访问的源
//		response.addHeader("Access-Control-Allow-Origin", "*");
//		// 设置允许跨域访问的方法
//		response.setHeader("Access-Control-Allow-Origin", referer);
//		response.setHeader("Access-Control-Allow-Headers", "authorization,cookies,*");
//		response.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS, DELETE");
//		response.setHeader("Access-Control-Max-Age", "3600");
//		// 跨域的有效期，在有效期内，无需检查跨域问题
//		response.addHeader("Access-Control-Max-Age", "3600");
//		response.getOutputStream().write(re.getBody());
	}




	/**
	 * 校验密码信息并取得密码
	 *
	 * @param pass
	 * @return
	 */
	public String getPass(HttpServletResponse response, String pass, String bodyStr) {
		//2:解析密码
		if (StringUtils.isEmpty(pass)) {
			log.error("非法请求,无密码");
			return null;
		}
		//2-1:校验密码
		String dPass = EncryptDlz.decryPos(pass);
		if (pass == null || dPass.length() <= 32) {
			log.error("非法请求，密码无效:dPass=" + dPass + " pass=" + pass);
			return null;
		}

		String ePass = dPass.substring(0, 32);
		String[] times = dPass.substring(32).split("a");
		long cTime = ValUtil.toLong(times[0]);
		if ("0".equals(times[1])) {
			//如果请求中没有密码，则返回服务器时间给客户端
			response.setHeader("stime", EncryptDlz.encryPos((1000 + new Random().nextInt(1000)) + "" + System.currentTimeMillis()));
		} else {
			if (Math.abs(cTime - ValUtil.toLong(times[1]) - System.currentTimeMillis()) > 10000) {
				log.error("非法请求，时间无效:" + dPass + " pass=" + pass);
				log.error("间隔时间：{} 客户端时间:{} 服务器时间：{} 密码：{}", times[1], DateUtil.getDateTimeStr(new Date(cTime)), DateUtil.getDateTimeStr(), ePass);
				byte[] bytes = EncryptDlz.decryWithOutTime(bodyStr, ePass);
				log.error("body:{}", bytes == null ? "error" : ByteUtil.getStr(bytes));
				response.setHeader("stime", EncryptDlz.encryPos((1000 + new Random().nextInt(1000)) + "" + System.currentTimeMillis()));
				return null;
			}
		}
		return ePass;
	}

	/**
	 * 校验密码信息并取得密码
	 *
	 * @return
	 */
	public ApiDto getApiDto(String bodyStr, String ePass) {
		ApiDto apiDto = null;
		try {
			String bodyJSON = EncryptDlz.decryAsString(bodyStr, ePass);
			if (bodyJSON == null) {
				return null;
			}
			apiDto = JacksonUtil.coverObj(bodyJSON, ApiDto.class);
		} catch (ValidateException e) {
			log.warn(e.getMsg() + " " + ePass);
		} catch (Exception e) {
			log.error(ExceptionUtils.getStackTrace(e));
		}
		return apiDto;
	}

	/**
	 * 构建api调用参数
	 *
	 * @return
	 */
	public HttpRequestParam<HttpDto> getCallPara(HttpServletRequest request, ApiDto apiDto, String host) throws IOException {
		String url = apiDto.getI();
		Map<String, Object> paras = apiDto.getP();
		Object body = apiDto.getB();

		//添加参数
		if (StringUtils.isNotEmpty(paras)) {
			if (url.indexOf("?") > -1) {
				url += "&";
			} else {
				url += "?";
			}
			url += HttpUtil.buildUrl(paras, "UTF-8");
		}

		HttpRequestParam<HttpDto> param = new HttpRequestParam<>(host + url, HttpDto.class);
		param.setResponseHandler(handler);

		//添加header
		if (apiDto.getH() != null) {
			param.getHeaders().putAll(apiDto.getH());
		}
		String ip = request.getHeader("x-forwarded-for");
		if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
			ip = request.getRemoteAddr();
		}
		param.addHeader("x-forwarded-for", ip);

		//添加body
		if (body != null) {
			param.setPayload(ValUtil.toStr(body));
			param.setMimeType("application/json");
		}
		return param;
	}

	public String getIp(HttpServletRequest request) {
		String ip = request.getHeader("x-forwarded-for");
		if (StringUtils.isEmpty(ip)) {
			ip = request.getHeader("x-real-ip");
		}
		if (StringUtils.isEmpty(ip)) {
			ip = request.getRemoteAddr();
		}
		return ip;
	}

	public void req(HttpServletRequest request,HttpServletResponse response,String bodyStr,GaProperties gaProperties) throws IOException {
		long l = System.currentTimeMillis();
		String referer = request.getHeader("referer");
		String pass = request.getHeader("p");
		String user = request.getHeader("u");
		String ip = getIp(request);
		String host=gaProperties.getHost();
		if (user != null) {
			String userStr = EncryptDlz.decryAsString(user, pass);
			if (userStr != null) {
				JSONMap user1 = new JSONMap(userStr);
				user = user1.getStr("id") + "|" + user1.getStr("login") + "|" + user1.getStr("name");
				if (user1.containsKey("host")) {
					host = user1.getStr("host");
				}
			} else {
				log.warn("非法请求:" + ip + " " + referer + " user:" + user + " p:" + pass);
			}
		} else {
			user = "";
		}

		//1.非法请求校验，校验请求来源
		if (!gaProperties.checkReferer(referer)) {
			log.warn("非法请求:" + ip + " " + referer + " user:" + user
				+ " bodyStr:" + bodyStr
				+ " p:" + pass
			);
			response.setStatus(404);
			return;
		}

		//2.校验密码信息并取得密码
		String ePass = getPass(response, pass, bodyStr);
		if (ePass == null) {
			log.warn(ip + " " + referer + " user:" + user
				+ " bodyStr:" + bodyStr
				+ " p:" + pass
			);
			response.setStatus(404);
			return;
		}

		//3.解密并解析出请求参数
		ApiDto apiDto = getApiDto(bodyStr, ePass);
		if (apiDto == null) {
			log.warn(ip + " " + referer + " user:" + user
				+ " bodyStr:" + bodyStr
				+ " ePass:" + ePass
			);
			response.setStatus(404);
			return;
		}

		//4.构建api调用参数
		HttpRequestParam<HttpDto> param = getCallPara(request, apiDto, host);
		param.getHeaders().put("trace_id", TraceUtil.getTraceid());
		try {
			HttpDto re = HttpEnum.valueOf(apiDto.getM().toUpperCase(Locale.ROOT)).send(param);
			response.setStatus(re.getStatus());
			response.setHeader("Content-Type", re.getHeaders().getStr("Content-Type"));
			response.setHeader("Connection", re.getHeaders().getStr("Connection"));
			byte[] body = re.getBody();
			if (re.getStatus() != 200) {
				log.warn("{} {} {}", re.getStatus(), user, new String(body, "UTF-8"));
			}
			if (re.getHeaders().containsKey("Content-disposition")) {
				response.setHeader("Content-disposition", re.getHeaders().getStr("Content-disposition"));
				response.getOutputStream().write(body);
				return;
			}
			response.getWriter().write(EncryptDlz.encry(body, ePass, body.length / 10240 + 2));
		} catch (SystemException e) {
			log.warn("referer=" + referer
				+ " x-real-ip:" + ip
				+ " X-Forwarded-For:" + request.getHeader("x-forwarded-for")
				+ " user:" + user
				+ " apiDto:" + ValUtil.toStr(apiDto)
			);
			log.error(ExceptionUtils.getStackTrace(e));
			response.setStatus(500);
			response.getWriter().write(EncryptDlz.encry(new JSONMap("msg", "服务器内部错误[" + e.getCode() + "]，请联系管理员").toString(), ePass, 2));
		} finally {
			log.info("{}ms {} {} {} {}",
				System.currentTimeMillis() - l,
				ip,
				referer,
				user,
				apiDto.getI());
		}
	}

	public boolean fileCheck(HttpServletRequest request,HttpServletResponse response) {
		String requestURI = request.getRequestURI();
		String token = request.getParameter("token");
		if (StringUtils.isEmpty(token)) {
			res404(requestURI, response, "无token参数");
			return false;
		}
		String pass = requestURI.substring(requestURI.lastIndexOf("/") + 1);
		String time = EncryptDlz.decryAsString(token, pass);
		if (StringUtils.isEmpty(time)) {
			res404(requestURI, response, "非法token：" + token);
			return false;
		}
		long l = Long.parseLong(time);
		if (l < System.currentTimeMillis()) {
			res404(requestURI, response, "token失效：" + token);
			return false;
		}
		return true;
	}


	private void res404(String requestURI, ServletResponse response, String msg) {
		((HttpServletResponse) response).setStatus(404);
		log.warn(msg + " url:" + requestURI);
	}

}

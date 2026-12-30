package com.dlz.boot.app.sys.ga;

import com.dlz.boot.app.sys.ga.config.GaProperties;
import com.dlz.boot.app.sys.ga.dto.ApiDto;
import com.dlz.kit.exception.ValidateException;
import com.dlz.kit.json.JSONMap;
import com.dlz.kit.util.*;
import lombok.extern.slf4j.Slf4j;
import com.dlz.boot.app.sys.ga.http.GaForwarder;
import com.dlz.boot.app.sys.ga.http.GaResponseWriter;
import com.dlz.kit.http.HttpException;

import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Random;

@Slf4j
@lombok.RequiredArgsConstructor
public class Ga {
    private final GaForwarder forwarder;

    public String getPass(HttpServletResponse response, String pass, String bodyStr) {
		//2:解析密码
		if (StringUtils.isEmpty(pass)) {
			log.error("非法请求,无密码");
			return null;
		}
		//2-1:校验密码
		String dPass = EncryptDlz.decryPos(pass);
		if (dPass == null || dPass.length() <= 32) {
			log.warn("GA 请求校验失败");
			return null;
		}

		String ePass = dPass.substring(0, 32);
		String[] times = dPass.substring(32).split("a");
        if (times.length != 2) return null;
		long cTime = ValUtil.toLong(times[0]);
		if ("0".equals(times[1])) {
			//如果请求中没有密码，则返回服务器时间给客户端
			response.setHeader("stime", EncryptDlz.encryPos((1000 + new Random().nextInt(1000)) + "" + System.currentTimeMillis()));
		} else {
			if (Math.abs(cTime - ValUtil.toLong(times[1]) - System.currentTimeMillis()) > 10000) {
				log.warn("GA 请求已过期");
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
			apiDto = com.dlz.kit.util.JsonUtil.readValue(bodyJSON, ApiDto.class);
		} catch (ValidateException e) {
			log.warn("GA 报文解析失败");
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
		String host = gaProperties.getHost();
		if (user != null) {
			String userStr = EncryptDlz.decryAsString(user, pass);
			if (userStr != null) {
				JSONMap user1 = new JSONMap(userStr);
				user = user1.getStr("id") + "|" + user1.getStr("login") + "|" + user1.getStr("name");
			} else {
				log.warn("GA 请求无效，来源 IP {}", ip);
			}
		} else {
			user = "";
		}

		//1.非法请求校验，校验请求来源
		if (!gaProperties.checkReferer(referer)) {
			log.warn("GA 请求无效，来源 IP {}", ip);
			response.setStatus(404);
			return;
		}

		//2.校验密码信息并取得密码
		String ePass = getPass(response, pass, bodyStr);
		if (ePass == null) {
			log.warn("GA 请求无效，来源 IP {}", ip);
			response.setStatus(404);
			return;
		}

		//3.解密并解析出请求参数
		ApiDto apiDto = getApiDto(bodyStr, ePass);
		if (apiDto == null) {
			log.warn("GA 请求无效，来源 IP {}", ip);
			response.setStatus(404);
			return;
		}

		//4.构建api调用参数
		try {
            GaResponseWriter.write(response, forwarder.forward(host, apiDto, ip), ePass);
        } catch (IllegalArgumentException invalid) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        } catch (HttpException failure) {
            log.warn("GA transport failed: {}", failure.getMessage());
            response.setStatus(HttpServletResponse.SC_BAD_GATEWAY);
            response.getWriter().write(EncryptDlz.encry(new JSONMap("msg", "上游服务不可用").toString(), ePass, 2));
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
			res404(requestURI, response, "非法token");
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

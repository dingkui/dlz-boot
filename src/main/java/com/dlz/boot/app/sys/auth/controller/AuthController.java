package com.dlz.boot.app.sys.auth.controller;

import com.dlz.boot.app.comm.base.Query;
import com.dlz.boot.app.sys.auth.config.DlzAppSysProperties;
import com.dlz.boot.app.sys.auth.constant.CacheNames;
import com.dlz.boot.app.sys.auth.constant.TokenConstant;
import com.dlz.boot.app.sys.auth.dto.AuthUserInfo;
import com.dlz.boot.app.sys.auth.provider.ITokenGranter;
import com.dlz.boot.app.sys.auth.provider.TokenGranterBuilder;
import com.dlz.boot.app.sys.auth.utils.TokenUtil;
import com.dlz.boot.app.sys.system.cache.SysCache;
import com.dlz.boot.app.sys.system.entity.LoginLog;
import com.dlz.boot.comm.api.R;
import com.dlz.boot.comm.constant.Const;
import com.dlz.boot.comm.support.Kv;
import com.dlz.boot.core.jwt.JwtUtil;
import com.dlz.boot.core.jwt.config.JwtProperties;
import com.dlz.boot.core.log.annotation.ApiLog;
import com.dlz.boot.core.secure.TokenInfo;
import com.dlz.boot.core.secure.TokenUser;
import com.dlz.boot.core.secure.utils.AuthUtil;
import com.dlz.comm.cache.CacheUtil;
import com.dlz.comm.exception.ValidateException;
import com.dlz.comm.json.JSONMap;
import com.dlz.comm.util.StringUtils;
import com.dlz.framework.db.modal.DB;
import com.dlz.framework.db.modal.para.SqlKeyQuery;
import com.dlz.framework.db.modal.result.Page;
import com.dlz.framework.db.modal.result.ResultMap;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.wf.captcha.SpecCaptcha;
import io.swagger.annotations.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.UUID;

/**
 * 令牌端点
 *
 * @author dk
 */
@ApiSort(1)
@RestController
@EnableConfigurationProperties(DlzAppSysProperties.class)
@RequestMapping(Const.AppName.NAME_PREFIX + "auth")
@Api(value = "用户授权认证", tags = "授权接口")
public class AuthController {
	@Autowired
	private DlzAppSysProperties properties;
	@Autowired
	private JwtProperties jwtProperties;

	@PostMapping("/loginCheck")
	public R loginCheck(@ApiParam(value = "是否在线") @RequestParam(required = false,defaultValue = "1") String online) {
		online = "0".equals(online)?"0":"1";
		TokenUser user = AuthUtil.getUser();
		boolean bool = false;
		if (StringUtils.isNotEmpty(user)){
			Date date = new Date();
			Long userId = user.getUserId();
			final int excute = DB.update(LoginLog.class)
					.set(LoginLog::getOnline, online)
					.set(LoginLog::getLastLoginTime, date)
					.eq(LoginLog::getUserId, userId)
					.excute();
			if(excute>0){
				return R.status(true);
			}
			LoginLog loginLog = new LoginLog();
			loginLog.setUserId(userId);
			loginLog.setUserName(user.getAccount());
			loginLog.setLastLoginTime(date);
			loginLog.setOnline(online);
			DB.save(loginLog);
			bool = true;
		}
		return  R.status(bool);
	}
	@GetMapping("/loginLogList")
	@ApiOperationSupport(order = 1)
	@ResponseBody
	@ApiImplicitParams({
			@ApiImplicitParam(name = "id", value = "项目ID"),
			@ApiImplicitParam(name = "user_id", value = "项目名称"),
			@ApiImplicitParam(name = "user_name", value = "问题发生阶段"),
			@ApiImplicitParam(name = "online", value = "是否在线"),
	})
	@ApiOperation(value = "登录用户信息-分页", notes = "传入proFw")
	public R<Page<ResultMap>> loginLogList(String id, String userId, String userName, String online, Query query) {
		DB.sqlExuter("key.sys.loginLog.off").excute();
		SqlKeyQuery pm = DB.sqlSelect("key.sys.loginLog.list");
		pm.addPara("id", id);
		pm.addPara("userId", userId);
		pm.addPara("userName", userName);
		pm.addPara("online", online);
		pm.page(query.toPage());
		return R.data(pm.queryPage());
	}

	@ApiLog("登录用户验证")
	@PostMapping("token")
	@ApiOperation(value = "获取认证令牌", notes = "账号:account,密码:password")
	public AuthUserInfo token(@ApiParam(value = "账号") @RequestParam(required = false) String username,
							  @ApiParam(value = "密码") @RequestParam(required = false) String password,
							  @ApiParam(value = "登录类型") @RequestParam String grant_type,
							  HttpServletRequest request) {
		String userType = request.getHeader(TokenUtil.USER_TYPE_HEADER_KEY);
		ITokenGranter granter = TokenGranterBuilder.getGranter(grant_type);
		Long userId = granter.grant(request);
		final AuthUserInfo userInfo = SysCache.getUserInfo(userId, userType);

		if (StringUtils.isEmpty(userInfo.getRoles())) {
			throw new ValidateException("未获得用户的角色信息");
		}

		TokenInfo tokenAccess = TokenUtil.createAccessToken(userInfo);
		TokenInfo tokenRefresh = TokenUtil.createRefreshToken(userInfo.getUserId());

		//返回accessToken
		userInfo.getInfos()
			.set(TokenConstant.ACCESS_TOKEN, tokenAccess.getToken())
			.set(TokenConstant.REFRESH_TOKEN, tokenRefresh.getToken())
//			.set(TokenConstant.TOKEN_TYPE, TokenConstant.BEARER)
//			.set(TokenConstant.EXPIRES_IN, tokenAccess.getExpire())
		;

		return userInfo;
	}
	@GetMapping("user-info")
	@ApiOperation(value = "取得用户信息")
	public AuthUserInfo userInfo(HttpServletRequest request) {
		String userType = request.getHeader(TokenUtil.USER_TYPE_HEADER_KEY);
		final Long userId = AuthUtil.getAuthedUser().getUserId();
		return SysCache.getUserInfo(userId,userType);
	}


	@GetMapping("logout")
	@ApiOperation(value = "退出登录")
	public Kv logout(HttpServletRequest request) {
		TokenUser user = AuthUtil.getUser();
		if (user != null && jwtProperties.getState()) {
			String token = JwtUtil.getToken(request.getHeader(TokenConstant.HEADER));
			JwtUtil.removeAccessToken(String.valueOf(user.getUserId()), token);
		}
		return Kv.create().set("success", "true").set("msg", "success");
	}

	@GetMapping("captcha")
	@ApiOperation(value = "获取验证码")
	public Kv captcha() {
		if (properties.getAuthCaptchaLength() <= 0) {
			return Kv.create().set("key", "1");
//            String key = "1";
//            String image = "data:image/gif;base64,R0lGODlhAQABAIAAAAUEBAAAACwAAAAAAQABAAACAkQBADs=";
//            if (CacheUtil.get(CacheNames.CAPTCHA_KEY, key) == null) {
//                CacheUtil.put(CacheNames.CAPTCHA_KEY, key, key, 3600000 * 24);
//            }
//            return Kv.create().set("key", key).set("image", image);
		}
		SpecCaptcha specCaptcha = new SpecCaptcha(130, 48, properties.getAuthCaptchaLength());
		specCaptcha.setCharType(properties.getAuthCaptchaType());
		String verCode = specCaptcha.text().toLowerCase();
		String key = UUID.randomUUID().toString();
		// 存入redis并设置过期时间为30分钟
		CacheUtil.put(CacheNames.CAPTCHA_KEY, key, verCode, 30000);
		// 将key和base64返回给前端
		return Kv.create().set("key", key).set("image", specCaptcha.toBase64());
	}

}

package com.dlz.boot.app.sys.auth.controller;

import com.dlz.boot.app.comm.constant.Const;
import com.dlz.boot.app.comm.secure.util.TokenUtil;
import com.dlz.boot.app.sys.auth.config.DlzAppSysProperties;
import com.dlz.boot.app.sys.auth.constant.CacheNames;
import com.dlz.boot.app.sys.auth.dto.AuthUserInfo;
import com.dlz.boot.app.sys.auth.provider.ITokenGranter;
import com.dlz.boot.app.sys.auth.provider.TokenGranterBuilder;
import com.dlz.boot.app.sys.system.cache.SysCache;
import com.dlz.boot.app.sys.system.entity.LoginLog;
import com.dlz.boot.base.api.Kv;
import com.dlz.boot.base.api.Query;
import com.dlz.boot.base.api.R;
import com.dlz.boot.base.auth.annotation.PreAuth;
import com.dlz.boot.base.auth.model.TokenUser;
import com.dlz.boot.base.auth.util.AuthUtil;
import com.dlz.boot.base.log.annotation.ApiLog;
import com.dlz.boot.base.util.net.WebUtil;
import com.dlz.db.DB;
import com.dlz.db.model.Page;
import com.dlz.db.model.ResultMap;
import com.dlz.kit.cache.CacheUtil;
import com.dlz.kit.util.StringUtils;
import com.dlz.kit.util.id.UuidUtil;
import com.wf.captcha.SpecCaptcha;
import io.swagger.annotations.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

/**
 * 令牌端点
 *
 * @author dk
 */
@RestController
@EnableConfigurationProperties(DlzAppSysProperties.class)
@RequestMapping(Const.AppName.NAME_PREFIX + "auth")
@Tag(name = "授权接口")
@lombok.RequiredArgsConstructor
public class AuthController {
    private final TokenGranterBuilder tokenGranters;
    private final TokenUtil tokens;

    private final DlzAppSysProperties properties;


    @PostMapping("/loginCheck")
    public R loginCheck(@ApiParam(value = "是否在线") @RequestParam(required = false,defaultValue = "1") String online) {
        online = "0".equals(online)?"0":"1";
        TokenUser user = AuthUtil.getUser();
        boolean bool = false;
        if (StringUtils.isNotEmpty(user)){
            Date date = new Date();
            Long userId = user.getUserId();
            final int execute = DB.pojo.updateWrapper(LoginLog.class)
                    .set(LoginLog::getOnline, online)
                    .set(LoginLog::getLastLoginTime, date)
                    .eq(LoginLog::getUserId, userId)
                    .execute();
            if(execute>0){
                return R.status(true);
            }
            LoginLog loginLog = new LoginLog();
            loginLog.setUserId(userId);
            loginLog.setUserName(user.getAccount());
            loginLog.setLastLoginTime(date);
            loginLog.setOnline(online);
            DB.pojo.insert(loginLog);
            bool = true;
        }
        return  R.status(bool);
    }
    @GetMapping("/loginLogList")
    @ResponseBody
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "主键"),
            @ApiImplicitParam(name = "userId", value = "用户ID"),
            @ApiImplicitParam(name = "userName", value = "用户名"),
            @ApiImplicitParam(name = "online", value = "是否在线"),
    })
    @ApiOperation(value = "登录用户信息-分页", notes = "按用户和在线状态筛选")
    public R<Page<ResultMap>> loginLogList(String id, String userId, String userName, String online, Query query) {
        var logs = DB.table.selectWrapper("sys_login_log");
        if (org.springframework.util.StringUtils.hasText(id)) {
            logs.eq("id", id);
        }
        if (org.springframework.util.StringUtils.hasText(userId)) {
            logs.eq("user_id", userId);
        }
        if (org.springframework.util.StringUtils.hasText(userName)) {
            logs.like("user_name", userName);
        }
        if (org.springframework.util.StringUtils.hasText(online)) {
            logs.eq("online", online);
        }
        return R.data(logs.setAllowFullQuery(true).orderByDesc("last_login_time").page(query.toPage()).queryPage());
    }

    /** 仅用于描述表单，实际登录仍由对应的 TokenGranter 读取参数。 */
    @Schema(name = "TokenForm", requiredProperties = "grant_type")
    public record TokenForm(
            @Schema(description = "授权方式", allowableValues = {"password", "refresh_token"}, defaultValue = "password")
            String grant_type,
            @Schema(description = "密码登录时填写账号") String username,
            @Schema(description = "密码登录时填写密码", format = "password") String password,
            @Schema(description = "刷新时填写上次登录返回的刷新令牌") String refresh_token) {
    }

    @ApiLog("登录用户验证")
    @PreAuth("permitAll()")
    @PostMapping("token")
    @Operation(summary = "获取认证令牌", description = "使用 password 登录或用 refresh_token 刷新令牌。"
            + "在文档授权中填写 bearer、一个空格和 infos.access_token。",
            parameters = {
                    @Parameter(in = ParameterIn.HEADER, name = TokenUtil.CAPTCHA_HEADER_KEY, description = "启用验证码时填写验证码标识"),
                    @Parameter(in = ParameterIn.HEADER, name = TokenUtil.CAPTCHA_HEADER_CODE, description = "启用验证码时填写验证码")
            },
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(mediaType = "application/x-www-form-urlencoded", schema = @Schema(implementation = TokenForm.class))))
    public AuthUserInfo token(@Parameter(hidden = true) @RequestParam(required = false) String username,
                              @Parameter(hidden = true) @RequestParam(required = false) String password,
                              @Parameter(hidden = true) @RequestParam String grant_type,
                              HttpServletRequest request) {
        String userType = request.getHeader(TokenUtil.USER_TYPE_HEADER_KEY);
        ITokenGranter granter = tokenGranters.getGranter(grant_type);
        Long userId = granter.grant(request);
        AuthUserInfo userInfo = SysCache.getUserInfo(userId, userType);

        TokenUtil.Pair pair = tokens.issue(userInfo);
        WebUtil.setCookie(TokenUtil.HEADER, pair.access().getToken(), "/", pair.access().getExpire());
        userInfo.getInfos()
                .set(TokenUtil.ACCESS_TOKEN, pair.access().getToken())
                .set(TokenUtil.REFRESH_TOKEN, pair.refresh().getToken());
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
        tokens.logout(TokenUtil.readToken(request));
        WebUtil.removeCookie(WebUtil.getResponse(), TokenUtil.HEADER);
        return Kv.create().set("success", "true").set("msg", "success");
    }

    @PreAuth("permitAll()")
    @GetMapping("captcha")
    @ApiOperation(value = "获取验证码")
    public Kv captcha() {
        if (properties.getAuthCaptchaLength() <= 0) {
            return Kv.create().set("key", "1");
        }
        SpecCaptcha specCaptcha = new SpecCaptcha(130, 48, properties.getAuthCaptchaLength());
        specCaptcha.setCharType(properties.getAuthCaptchaType());
        String verCode = specCaptcha.text().toLowerCase();
        String key = UuidUtil.randomUUID();
        // 验证码有效期为 5 分钟
        CacheUtil.put(CacheNames.CAPTCHA_KEY, key, verCode, 300);
        // 将key和base64返回给前端
        return Kv.create().set("key", key).set("image", specCaptcha.toBase64());
    }

}

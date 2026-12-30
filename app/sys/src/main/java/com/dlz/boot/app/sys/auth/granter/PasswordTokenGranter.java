package com.dlz.boot.app.sys.auth.granter;

import com.dlz.boot.app.comm.secure.util.TokenUtil;
import com.dlz.boot.app.sys.auth.config.DlzAppSysProperties;
import com.dlz.boot.app.sys.auth.constant.CacheNames;
import com.dlz.boot.app.sys.auth.provider.ITokenGranter;
import com.dlz.boot.app.sys.auth.utils.PasswordUtil;
import com.dlz.boot.app.sys.system.cache.ParamCache;
import com.dlz.boot.app.sys.system.cache.SysCache;
import com.dlz.boot.app.sys.system.cache.SysCacheEnums;
import com.dlz.boot.app.sys.system.entity.User;
import com.dlz.boot.app.sys.system.service.IRemoteLoginService;
import com.dlz.boot.base.util.text.StringUtil;
import com.dlz.db.DB;
import com.dlz.kit.cache.CacheUtil;
import com.dlz.kit.exception.ValidateException;
import com.dlz.kit.util.StringUtils;
import com.dlz.kit.util.ValUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

/**
 * 验证码TokenGranter
 *
 * @author dk
 */
@Component
@lombok.RequiredArgsConstructor
public class PasswordTokenGranter implements ITokenGranter {

    public static final String GRANT_TYPE = "password";
    public static final Integer FAIL_COUNT = 5;
    public static final String FAIL_COUNT_VALUE = "account.failCount";

    private final DlzAppSysProperties properties;

    private final org.springframework.beans.factory.ObjectProvider<IRemoteLoginService> remoteProvider;

    @Override
    public Long grant(HttpServletRequest request) {
        if(properties.getAuthCaptchaLength() > 0){
            // 获取验证码信息
            String key = request.getHeader(TokenUtil.CAPTCHA_HEADER_KEY);
            String code = request.getHeader(TokenUtil.CAPTCHA_HEADER_CODE);
            // 获取验证码
            if (StringUtils.isBlank(key)) {
                throw new ValidateException("验证码不正确");
            }
            String redisCode = (String)CacheUtil.get(CacheNames.CAPTCHA_KEY,key);
            CacheUtil.evict(CacheNames.CAPTCHA_KEY, key);
            // 判断验证码
            if (code == null || !StringUtil.equalsIgnoreCase(redisCode, code)) {
                throw new ValidateException("验证码不正确");
            }
        }

        String account = request.getParameter("username");
        String password = request.getParameter("password");

        if (StringUtils.isBlank(account)) {
            throw new ValidateException("请输入用户名");
        }
        if (StringUtils.isBlank(password)) {
            throw new ValidateException("请输入密码");
        }
        // 判断登录是否锁定
        int cnt = ValUtil.toInt(CacheUtil.get(CacheNames.USER_FAIL_KEY, account), 0);
        int failCount = ParamCache.getInt(FAIL_COUNT_VALUE, FAIL_COUNT);
        if (cnt >= failCount) {
            throw new ValidateException("登录错误次数过多,请稍后再试");
        }

        // 获取用户类型
        Long userId = null;

        User user = SysCache.getUser(account);
        String stored = user == null ? null : user.getPassword();
        String legacy = request.getParameter("legacyPwd");
        boolean migrate = PasswordUtil.isLegacy(stored) && PasswordUtil.isTransport(password);
        if (migrate && StringUtils.isBlank(legacy)) {
            throw new ValidateException("LEGACY_PWD_REQUIRED");
        }
        if (user != null && PasswordUtil.verify(stored, migrate ? legacy : password)) {
            userId = user.getId();
            if (migrate) {
                // 仅旧客户端显式提交新旧两份凭据并通过校验时升级，避免覆盖并发改密。
                int changed = DB.pojo.updateWrapper(User.class)
                        .set(User::getPassword, PasswordUtil.hash(password))
                        .eq(User::getId, userId).eq(User::getPassword, stored).execute();
                SysCacheEnums.USER.clear();
                if (changed != 1) {
                    throw new ValidateException("登录信息已变化，请重新登录");
                }
            }
        } else if (remoteProvider.getIfAvailable() != null) {
            User login = remoteProvider.getObject().login(account, password);
            if (login != null) {
                userId = login.getId();
            }
        }

        if (userId==null) {
            // 错误次数锁定
            int minutes = Math.max(1, ParamCache.getInt("account.failLockMinutes", 20));
            CacheUtil.put(CacheNames.USER_FAIL_KEY, account, cnt + 1, (int) Math.min(Integer.MAX_VALUE, java.util.concurrent.TimeUnit.MINUTES.toSeconds(minutes)));
            throw new ValidateException("用户名或密码不正确");
        }

        // 成功则清除登录错误次数
        CacheUtil.evict(CacheNames.USER_FAIL_KEY, account);
        return userId;
    }

}

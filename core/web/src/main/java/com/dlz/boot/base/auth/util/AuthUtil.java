package com.dlz.boot.base.auth.util;

import com.dlz.boot.base.api.ResultCode;
import com.dlz.boot.base.auth.constant.RoleConstant;
import com.dlz.boot.base.auth.exception.SecureException;
import com.dlz.boot.base.auth.model.TokenUser;
import com.dlz.boot.base.util.net.WebUtil;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import com.dlz.boot.base.auth.PermissionChecker;
import com.dlz.boot.base.auth.RoleProvider;

/**
 * Auth工具类
 *
 * @author dk
 */
public class AuthUtil {
    private static final String REQUEST_ATTR_USER = AuthUtil.class.getName() + ".user";
    private static final String REQUEST_ROLES = AuthUtil.class.getName() + ".roles";
    private static final String REQUEST_CHECKER = AuthUtil.class.getName() + ".checker";

    public static TokenUser resolve(HttpServletRequest request, ITokenUserExtractor extractor, RoleProvider roles, PermissionChecker checker) {
        if (request.getAttribute(REQUEST_CHECKER) == null) {
            TokenUser user = extractor.getUser(request);
            request.setAttribute(REQUEST_ATTR_USER, user);
            request.setAttribute(REQUEST_ROLES, roles);
            request.setAttribute(REQUEST_CHECKER, checker);
            WebUtil.setUserAccount(request, user == null ? null : user.getAccount());
        }
        return getUser(request);
    }

    public static TokenUser getUser() {
        return getUser(WebUtil.getRequest());
    }

    public static TokenUser getUser(HttpServletRequest request) {
        return request == null ? null : (TokenUser) request.getAttribute(REQUEST_ATTR_USER);
    }

    public static boolean hasPermission(String permission) {
        TokenUser user = getAuthedUser();
        PermissionChecker checker = (PermissionChecker) WebUtil.getRequest().getAttribute(REQUEST_CHECKER);
        return checker != null && checker.hasPermission(user, permission);
    }

    public static TokenUser getAuthedUser() {
        //用户未登录则无权限
        TokenUser user = getUser();
        if (user != null) {
            return user;
        }
        throw new SecureException(ResultCode.UN_AUTHORIZED, new RuntimeException("登录信息失效"));
    }

    /**
     * 是否为超管（必须登录）
     *
     * @return boolean
     */
    public static boolean isAdministrator(List<String> roles) {
        return roles != null && roles.contains(RoleConstant.ADMINISTRATOR);
    }
    /**
     * 是否为超管（必须登录）
     *
     * @return boolean
     */
    public static boolean isAdministrator() {
        return isAdministrator(getUserRole());
    }

    /**
     * 获取用户id（必须登录）
     *
     * @return userId
     */
    public static Long getUserId() {
        return getAuthedUser().getUserId();
    }

    /**
     * 获取用户账号（不一定登录）
     *
     * @param request request
     * @return userAccount
     */
    public static String getUserAccount(HttpServletRequest request) {
        TokenUser user = getUser(request);
        return (null == user) ?  "" : user.getAccount();
    }

    /**
     * 获取用户部门（必须登录）
     *
     * @return userName
     */
    public static String getDeptId() {
        return getAuthedUser().getDeptId();
    }
    /**
     * 获取用户部门（必须登录）
     *
     * @return userName
     */
    public static String getPostId() {
        return getAuthedUser().getPostId();
    }

    /**
     * 获取用户角色（必须登录）
     *
     * @return userName
     */
    public static List<String> getUserRole() {
        TokenUser user = getAuthedUser();
        return ((RoleProvider) WebUtil.getRequest().getAttribute(REQUEST_ROLES)).roles(user);
    }
}

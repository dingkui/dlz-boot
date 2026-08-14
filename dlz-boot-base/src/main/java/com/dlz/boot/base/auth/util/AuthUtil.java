package com.dlz.boot.base.auth.util;

import com.dlz.boot.base.api.ResultCode;
import com.dlz.boot.base.auth.constant.RoleConstant;
import com.dlz.boot.base.auth.exception.SecureException;
import com.dlz.boot.base.auth.model.TokenUser;
import com.dlz.boot.base.util.net.WebUtil;
import com.dlz.kit.consts.Str;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * Auth工具类
 *
 * @author dk
 */
public class AuthUtil {
    private static final String REQUEST_ATTR_USER = "REQUEST_ATTR_USER";
    private static ITokenUserExtractor tokenUserExtractor;
    public static void setTokenUserExtractor(ITokenUserExtractor tokenUserExtractor) {
        AuthUtil.tokenUserExtractor = tokenUserExtractor;
    }

    /**
     * 获取用户信息
     *
     * @return TokenUser
     */
    public static TokenUser getUser() {
        return getUser(WebUtil.getRequest());
    }

    /**
     *  获取用户信息（不一定登录）
     *
     * @param request request
     * @return Claims
     */
    public static TokenUser getUser(HttpServletRequest request) {
        if (request == null || tokenUserExtractor ==null) {
            return null;
        }
        //从 request 中获取
        TokenUser TokenUser = (TokenUser)request.getAttribute(REQUEST_ATTR_USER);
        if (TokenUser != null) {
            return TokenUser;
        }
        // 获取 User
        TokenUser = tokenUserExtractor.getUser(request);
        if (TokenUser != null) {
            // 设置到 request 中
            request.setAttribute(REQUEST_ATTR_USER, TokenUser);
        }
        return TokenUser;
    }
    /**
     * 获取用户信息（必须登录）
     *
     * @return TokenUser
     */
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
        return roles.contains(RoleConstant.ADMINISTRATOR);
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
        return (null == user) ?  Str.EMPTY : user.getAccount();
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
        return getAuthedUser().getRoles();
    }
}

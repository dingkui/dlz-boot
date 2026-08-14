package com.dlz.boot.app.sys.auth.aspect;

import com.dlz.boot.app.sys.system.cache.SysCache;
import com.dlz.boot.base.api.ResultCode;
import com.dlz.boot.base.auth.constant.RoleConstant;
import com.dlz.boot.base.auth.exception.SecureException;
import com.dlz.boot.base.auth.model.TokenUser;
import com.dlz.boot.base.auth.util.AuthUtil;
import com.dlz.boot.base.util.net.WebUtil;
import com.dlz.boot.base.util.text.StringUtil;
import com.dlz.kit.util.DateUtil;
import com.dlz.kit.util.StringUtils;
import com.dlz.kit.util.ValUtil;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 权限判断
 *
 * @author dk
 */
public class AuthFun {
    public static final String IS_ADMINISTRATOR = "isAdministrator()"; //是有超管角色
    public static final String IS_SYS_ADMIN = "isSysAdmin()"; //有app管理员角色
    public static final String PERMIT_ALL = "permitAll()"; //放行所有请求
    public static final String HAS_AUTH = "hasAuth()"; //放行所有请求

	public static final AuthFun me = new AuthFun();

	public static void checkPermision(String name){
		if (!me.hasPermission(name)) {
			final String message = StringUtils.formatMsg("无权限!perm:{} user:{}", name, AuthUtil.getAuthedUser().getAccount());
			throw new SecureException(ResultCode.FORBIDDEN,new RuntimeException(message));
		}
	}
	public static void checkSqlPermision(String sqlKey){
		if (!me.permisionSql(sqlKey)) {
			final String message = StringUtils.formatMsg("无权限!sqlKey:{} user:{}", sqlKey, AuthUtil.getAuthedUser().getAccount());
			throw new SecureException(ResultCode.FORBIDDEN,new RuntimeException(message));
		}
	}

	public boolean permisionSql(String sqlKey) {
		String sqlRole = SysCache.getSqlRoles(sqlKey);
		//未配置角色表示所有用户都可以执行
		if (StringUtil.isBlank(sqlRole)) {
			return true;
		}
		//用户未登录则无权限
		TokenUser user = AuthUtil.getAuthedUser();
		List<String> userRole = user.getRoles();
		//用户无角色则无权限
		if (StringUtil.isEmpty(userRole)) {
			return false;
		}
		//超级管理员则无限制
		if (userRole.contains(RoleConstant.ADMINISTRATOR)) {
			return true;
		}
		Set<String> sqlRoleSet = Arrays.stream(sqlRole.split(",")).collect(Collectors.toSet());
		//用户角色中有配置的角色则有权限
		return Collections.disjoint(sqlRoleSet, userRole);
	}
	/**
	 * 判断角色是否具有接口权限
	 *
	 * @return {boolean}
	 */
	public boolean permitUri() {
		HttpServletRequest request = WebUtil.getRequest();
		TokenUser user = AuthUtil.getUser();
		if (request == null || user == null) {
			return false;
		}
		String uri = request.getRequestURI();
		Set<String> paths = SysCache.getPermissionPath(user.getRoleId());
		if (paths.size() == 0) {
			return false;
		}
		return paths.stream().anyMatch(uri::contains);
	}
	/**
	 * 判断角色是否具有接口权限
	 *
	 * @param permission 权限编号
	 * @return {boolean}
	 */
	public boolean hasPermission(String permission) {
		TokenUser user = AuthUtil.getUser();
		if (user == null) {
			throw new SecureException(ResultCode.UN_AUTHORIZED,new RuntimeException("hasPermission:"+permission));
		}
		//超级管理员则无限制
		if(user.getRoles().contains(RoleConstant.ADMINISTRATOR)){
			return true;
		}
		return SysCache.hasPermissionCode(permission,user.getRoleId());
	}

	/**
	 * 放行所有请求
	 *
	 * @return {boolean}
	 */
	public boolean permitAll() {
		return true;
	}

	/**
	 * 只有超管角色才可访问
	 *
	 * @return {boolean}
	 */
	public boolean isAdministrator() {
		return hasRole(RoleConstant.ADMINISTRATOR);
	}
	/**
	 * 只有系统超管角色才可访问
	 *
	 * @return {boolean}
	 */
	public boolean isSysAdmin() {
		return hasRole(RoleConstant.ADMIN_SYS);
	}

	/**
	 * 是否已授权
	 *
	 * @return {boolean}
	 */
	public boolean hasAuth() {
		return StringUtils.isNotEmpty(AuthUtil.getUser());
	}

	/**
	 * 是否有时间授权
	 *
	 * @param start 开始时间
	 * @param end   结束时间
	 * @return {boolean}
	 */
	public boolean hasTimeAuth(Integer start, Integer end) {
		Integer hour = ValUtil.toInt(DateUtil.formatter("HH").formatNow());
		return hour >= start && hour <= end;
	}

	/**
	 * 判断是否有该角色权限
	 *
	 * @param role 单角色
	 * @return {boolean}
	 */
	public boolean hasRole(String role) {
		return hasAnyRole(RoleConstant.ADMINISTRATOR,role);
	}

	/**
	 * 判断是否具有所有角色权限
	 *
	 * @param role 角色集合
	 * @return {boolean}
	 */
	public boolean hasAllRole(String... role) {
		for (String r : role) {
			if (!hasRole(r)) {
				return false;
			}
		}
		return true;
	}

	/**
	 * 判断是否有该角色权限
	 *
	 * @param role 角色集合
	 * @return {boolean}
	 */
	public boolean hasAnyRole(String... role) {
		TokenUser user = AuthUtil.getUser();
		if (user == null) {
			return false;
		}
		List<String> roles = user.getRoles();
		if (StringUtil.isEmpty(roles)) {
			return false;
		}
		for (String r : role) {
			if (roles.contains(r)) {
				return true;
			}
		}
		return false;
	}

}

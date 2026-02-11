package com.dlz.boot.app.sys.auth.aspect;

/**
 * 系统默认角色
 *
 * @author dk
 */
public class RoleConstant {
	public static final String ADMINISTRATOR = "administrator";//超管别名
	public static final String ADMIN_SYS = "admin";//超管别名
	public static final String IS_ADMINISTRATOR = "isAdministrator()"; //是有超管角色
	public static final String IS_SYS_ADMIN = "isSysAdmin()"; //有app管理员角色
	public static final String PERMIT_ALL = "permitAll()"; //放行所有请求
	public static final String HAS_AUTH = "hasAuth()"; //放行所有请求
}

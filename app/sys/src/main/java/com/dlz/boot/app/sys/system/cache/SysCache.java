package com.dlz.boot.app.sys.system.cache;

import com.dlz.boot.app.comm.constant.Const;
import com.dlz.boot.app.sys.auth.dto.AuthUserInfo;
import com.dlz.boot.app.sys.auth.enums.UserEnum;
import com.dlz.boot.app.sys.system.dto.MenuDTO;
import com.dlz.boot.app.sys.system.entity.*;
import com.dlz.boot.base.api.Kv;
import com.dlz.boot.base.api.ResultCode;
import com.dlz.boot.base.auth.exception.SecureException;
import com.dlz.boot.base.auth.util.AuthUtil;
import com.dlz.boot.base.util.function.Func;
import com.dlz.boot.base.util.text.StringUtil;
import com.dlz.db.DB;
import com.dlz.db.wrapper.SqlQuery;
import com.dlz.kit.util.ValUtil;
import com.dlz.kit.json.core.JsonTypes;



import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 系统缓存
 *
 * @author dk
 */
public class SysCache {
	/**
	 * 获取菜单
	 *
	 * @param id 主键
	 * @return 菜单
	 */
	public static Menu getMenu(Long id) {
		return SysCacheEnums.MENU.get("byId:" + id, Menu.class, () -> DB.pojo.selectWrapper(Menu.class).eq("id", id).queryBean());
	}

	/**
	 * 获取角色权限路径
	 *
	 * @return
	 */
	public static Set<String> getPermissionPath(String roleIds) {
		Long[] roleIdsA = Func.toLongArray(roleIds);
		if (roleIdsA.length == 0) {
			return Collections.emptySet();
		}
		return SysCacheEnums.MENU.get("pathByIds:" + roleIds, JsonTypes.parameterized(Set.class, String.class), () -> {

			String roleIdReplace = Arrays.stream(roleIdsA).map(item -> "?").collect(Collectors.joining(","));

			String sql = "select m.path from sys_menu m join sys_role_menu rm on m.id=rm.menu_id "
					+ "join sys_role r on rm.role_id=r.id where m.category=2 and m.deleted=0 and r.deleted=0 "
					+ "and rm.role_id in(" + roleIdReplace + ")";
			return DB.jdbc.selectWrapper(sql, (Object[]) roleIdsA).queryStrList().stream().collect(Collectors.toSet());
		});
	}

	/**
	 * 获取角色权限编码
	 *
	 * @return
	 */
	public static Boolean hasPermissionCode(String code, String roleIds) {
		if (StringUtil.isEmpty(roleIds)) {
			return false;
		}
		return SysCacheEnums.MENU.get("hasPermissionCode:" + code + ":" + roleIds, Boolean.class, () -> {
			List<Long> roleIdsA = ValUtil.toList(roleIds, Long.class);
			if (StringUtil.isEmpty(roleIdsA)) {
				return false;
			}

			String roleIdReplace = roleIdsA.stream().map(item -> "?").collect(Collectors.joining(","));
			List<Object> args = new ArrayList<>(Collections.singletonList(code));
			args.addAll(roleIdsA);
			String sql = "select m.code from sys_menu m join sys_role_menu rm on m.id=rm.menu_id "
					+ "join sys_role r on rm.role_id=r.id where m.deleted=0 and r.deleted=0 "
					+ "and m.code=? and rm.role_id in(" + roleIdReplace + ")";
			return !DB.jdbc.selectWrapper(sql, args.toArray()).queryStrList().isEmpty();
		});
	}

	/**
	 * 获取Sql权限
	 *
	 * @return
	 */
	public static String getSqlRoles(String key) {
		return SysCacheEnums.SQL.get(key, String.class, () -> {

			List<Object> args = new ArrayList<>(Collections.singletonList(key));
			String sql = "select sql_role from sys_sql where sql_key = ?";
			List<String> re = DB.jdbc.selectWrapper(sql, args.toArray()).queryStrList();
			return re.size() == 0 ? "" : re.get(0);
		});
	}

	public static List<Kv> authRoutes(String roleIds) {
		if (StringUtil.isEmpty(roleIds)) {
			return new ArrayList<>();
		}
		return SysCacheEnums.MENU.get("route:" + roleIds, JsonTypes.listOf(Kv.class), () -> {
			List<Long> roleIdsA = ValUtil.toList(roleIds, Long.class);
			if (StringUtil.isEmpty(roleIdsA)) {
				return new ArrayList<>();
			}
			List<MenuDTO> routes = DB.sql.selectWrapper("key.sys.routes")
				.addPara("roleIds", roleIdsA)
				.queryList(MenuDTO.class);
			List<Kv> list = new ArrayList<>();
			routes.forEach(route -> list.add(Kv.create().set(route.getPath(), Kv.create().set("authority", Func.toStrArray(route.getAlias())))));
			return list;
		});
	}

	/**
	 * 获取部门
	 *
	 * @param id 主键
	 * @return 部门
	 */
	public static Dept getDept(Long id) {
		return SysCacheEnums.DEPT.get("byId:" + ValUtil.toStr(id), Dept.class, () -> DB.pojo.selectWrapper(Dept.class).eq("id", id).queryBean());
	}

	/**
	 * 获取部门id
	 *
	 * @param deptNames 部门名模糊查询
	 * @return 部门id
	 */
	public static String getDeptIds(String deptNames) {
		if (StringUtil.isBlank(deptNames)) {
			return "";
		}
		return SysCacheEnums.DEPT.get("idByName:" + deptNames, String.class, () -> {
			List<String> names = Func.toStrList(deptNames);
			return DB.pojo.selectWrapper(Dept.class).select(Dept::getId)
				.eq(Dept::getDeleted, 0)
				.ors(or -> names.forEach(name -> or.like(Dept::getDeptName, name)))
				.queryStrList().stream().collect(Collectors.joining(","));
		});
	}

	/**
	 * 获取部门名集合
	 *
	 * @param deptIds 主键集合
	 * @return 部门名
	 */
	public static List<String> getDeptNames(String deptIds) {
		return SysCacheEnums.DEPT.get("nameByid：" + deptIds, JsonTypes.listOf(String.class), () ->
			DB.pojo.selectWrapper(Dept.class).select(Dept::getDeptName)
				.in(Dept::getId, deptIds)
				.eq(Dept::getDeleted, 0)
				.queryStrList());
	}

	/**
	 * 获取岗位
	 *
	 * @param id 主键
	 * @return
	 */
	public static Post getPost(Long id) {
		return SysCacheEnums.POST.get("byId:" + id, Post.class, () -> DB.pojo.selectWrapper(Post.class).eq("id", id).queryBean());
	}

	/**
	 * 获取岗位id
	 *
	 * @param postNames 岗位名模糊查询
	 * @return
	 */
	public static String getPostIds(String postNames) {
		if (StringUtil.isBlank(postNames)) {
			return "";
		}
		return SysCacheEnums.POST.get("idByName:" + postNames, String.class, () -> {
			List<String> names = Func.toStrList(postNames);
			return DB.pojo.selectWrapper(Post.class).select(Post::getId)
				.eq(Post::getDeleted, 0)
				.ors(or -> names.forEach(name -> or.like(Post::getPostName, name)))
				.queryStrList().stream().collect(Collectors.joining(","));
		});
	}

	/**
	 * 获取岗位名集合
	 *
	 * @param postIds 主键集合
	 * @return 岗位名
	 */
	public static List<String> getPostNames(String postIds) {
		return SysCacheEnums.POST.get("nameById：" + postIds, JsonTypes.listOf(String.class), () ->
			DB.pojo.selectWrapper(Post.class).select( Post::getPostName)
				.in(Post::getId, postIds)
				.eq(Post::getDeleted, 0)
				.queryStrList());
	}

	/**
	 * 获取角色
	 *
	 * @param id 主键
	 * @return Role
	 */
	public static Role getRole(Long id) {
		return SysCacheEnums.ROLE.get("byId:" + id, Role.class, () -> DB.pojo.selectWrapper(Role.class).eq(Role::getId, id).queryBean());
	}

	/**
	 * 获取角色id
	 *
	 * @param roleNames 角色名
	 * @return
	 */
	public static String getRoleIds(String roleNames) {
		if (StringUtil.isBlank(roleNames)) {
			return "";
		}
		return SysCacheEnums.ROLE.get("idByName：" + roleNames, String.class, () ->
			DB.pojo.selectWrapper(Role.class).select(Role::getId)
				.ors(or -> Func.toStrList(roleNames).forEach(name -> or.eq(Role::getRoleName, name)))
				.eq(Role::getDeleted, 0)
				.queryStrList()
				.stream()
				.collect(Collectors.joining(",")));
	}

	/**
	 * 获取角色名集合
	 *
	 * @param roleIds 主键集合
	 * @return 角色名
	 */
	public static List<String> getRoleNames(String roleIds) {
		return SysCacheEnums.ROLE.get("nameById：" + roleIds, JsonTypes.listOf(String.class), () ->
			DB.pojo.selectWrapper(Role.class).select(Role::getRoleName)
				.in(Role::getId, roleIds)
				.eq(Role::getDeleted, 0)
				.queryStrList());
	}

	/**
	 * 获取角色别名集合
	 *
	 * @param roleIds 主键集合
	 * @return 角色别名
	 */
	public static List<String> getRoleAlias(String roleIds) {
		if (StringUtil.isBlank(roleIds)) {
			return Collections.emptyList();
		}
		return SysCacheEnums.ROLE.get("alias.id:" + roleIds, JsonTypes.listOf(String.class), () ->
			DB.pojo.selectWrapper(Role.class).select(Role::getRoleAlias)
				.in(Role::getId, roleIds)
				.eq(Role::getDeleted, 0)
				.queryStrList());
	}

	/**
	 * 获取用户
	 *
	 * @param userId 用户id
	 * @return
	 */
	public static User getUser(Long userId) {
		if (userId == null) {
			return null;
		}
		return SysCacheEnums.USER.get("byId:" + userId, User.class, () -> DB.pojo.selectWrapper(User.class).eq(User::getId, userId).queryBean());
	}

	/**
	 * 获取用户
	 *
	 * @param userId 用户id
	 * @return
	 */
	public static AuthUserInfo getUserInfo(Long userId, String userType) {
		final String  userEnumName = UserEnum.valOf(userType).getName();
		// 用户基础信息可缓存，令牌容器和密码过期状态必须逐请求计算。
		final User user = getUser(userId);
		if (user == null || !Objects.equals(user.getDeleted(), 0)
				|| (user.getStatus() != null && user.getStatus() != 1)) {
			throw new SecureException(ResultCode.UN_AUTHORIZED);
		}
		List<String> roleAlias = getRoleAlias(user.getRoleId());
		if (roleAlias.isEmpty()) {
			throw new com.dlz.kit.exception.ValidateException("未获得用户的角色信息");
		}

		final SqlQuery sqlQuery = DB.sql.selectWrapper("key.menu.buttons");
		if(!AuthUtil.isAdministrator(roleAlias)){
			sqlQuery.addPara("roles", user.getRoleId());
		}
		final List<String> permissions = sqlQuery.queryList(Menu.class)
			.stream()
			.map(Menu::getCode)
			.distinct()
			.collect(Collectors.toList());
		final AuthUserInfo userInfoDto = new AuthUserInfo();
		userInfoDto.setUserId(user.getId());
		userInfoDto.setName(user.getName());
		userInfoDto.setAccount(user.getAccount());
		userInfoDto.setAvatar(user.getAvatar());
		userInfoDto.setPermission(permissions);
		userInfoDto.setRoles(roleAlias);
		userInfoDto.setDeptId(user.getDeptId());
		userInfoDto.setPostId(user.getPostId());
		userInfoDto.setRoleId(user.getRoleId());
		userInfoDto.setUserType(userEnumName);
		int days = ParamCache.getInt("account.passwordExpireDays", 90);
		userInfoDto.setPwdExpired(days > 0 && (user.getPwdUpdateTime() == null
				|| System.currentTimeMillis() - user.getPwdUpdateTime().getTime() >= TimeUnit.DAYS.toMillis(days)));
		return userInfoDto;
	}

	/**
	 * 获取用户
	 *
	 * @param account 账号名
	 * @return
	 */
	public static User getUser(String account) {
		Long id = getUserId(account);
		return id == null ? null : getUser(id);
	}

	/**
	 * 获取用户
	 *
	 * @param account 账号名
	 * @return
	 */
	public static Long getUserId(String account) {
		return SysCacheEnums.USER.get("idByAccount:" + account, Long.class, () ->
			DB.pojo.selectWrapper(User.class).select(User::getId).eq(User::getAccount, account)
				.eq(User::getDeleted, Const.DlzConstant.DB_NOT_DELETED)
				.queryLong());
	}
}

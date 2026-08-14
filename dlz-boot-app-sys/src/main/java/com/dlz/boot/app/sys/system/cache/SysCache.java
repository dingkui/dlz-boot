package com.dlz.boot.app.sys.system.cache;

import com.dlz.boot.app.comm.constant.Const;
import com.dlz.boot.app.sys.auth.dto.AuthUserInfo;
import com.dlz.boot.app.sys.auth.enums.UserEnum;
import com.dlz.boot.app.sys.system.dto.MenuDTO;
import com.dlz.boot.app.sys.system.entity.*;
import com.dlz.boot.base.api.Kv;
import com.dlz.boot.base.auth.util.AuthUtil;
import com.dlz.boot.base.util.function.Func;
import com.dlz.boot.base.util.text.StringUtil;
import com.dlz.db.modal.DB;
import com.dlz.db.modal.wrapper.SqlQuery;
import com.dlz.kit.util.ValUtil;
import com.dlz.spring.holder.SpringHolder;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.*;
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
		return SysCacheEnums.MENU.get("byId:" + id, () -> DB.pojo.selectWrapper(Menu.class).eq("id", id).queryBean());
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
		return SysCacheEnums.MENU.get("pathByIds:" + roleIds, () -> {
			JdbcTemplate jdbcTemplate = SpringHolder.getBean(JdbcTemplate.class);
			String roleIdReplace = Arrays.stream(roleIdsA).map(item -> "?").collect(Collectors.joining(","));

			String sql = "select path from sys_menu where id in (select menu_id from sys_role_menu where category = 2 and role_id in(" + roleIdReplace + "))";
			return jdbcTemplate.queryForList(sql, roleIdsA, String.class).stream().collect(Collectors.toSet());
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
		return SysCacheEnums.MENU.get("hasPermissionCode:" + code + ":" + roleIds, () -> {
			List<Long> roleIdsA = ValUtil.toList(roleIds, Long.class);
			if (StringUtil.isEmpty(roleIdsA)) {
				return false;
			}
			JdbcTemplate jdbcTemplate = SpringHolder.getBean(JdbcTemplate.class);
			String roleIdReplace = roleIdsA.stream().map(item -> "?").collect(Collectors.joining(","));
			List<Object> args = new ArrayList<>(Collections.singletonList(code));
			args.addAll(roleIdsA);
			String sql = "select code from sys_menu where code=? and id in (select menu_id from sys_role_menu where role_id in(" + roleIdReplace + "))";
			return jdbcTemplate.queryForList(sql, args.toArray(), String.class).size() > 0;
		});
	}

	/**
	 * 获取Sql权限
	 *
	 * @return
	 */
	public static String getSqlRoles(String key) {
		return SysCacheEnums.SQL.get(key, () -> {
			JdbcTemplate jdbcTemplate = SpringHolder.getBean(JdbcTemplate.class);
			List<Object> args = new ArrayList<>(Collections.singletonList(key));
			String sql = "select sql_role from sys_sql where sql_key = ?";
			List<String> re = jdbcTemplate.queryForList(sql, args.toArray(), String.class);
			return re.size() == 0 ? "" : re.get(0);
		});
	}


	public static List<Kv> authRoutes(String roleIds) {
		if (StringUtil.isEmpty(roleIds)) {
			return new ArrayList<>();
		}
		return SysCacheEnums.MENU.get("route:" + roleIds, () -> {
			List<Long> roleIdsA = ValUtil.toList(roleIds, Long.class);
			if (StringUtil.isEmpty(roleIdsA)) {
				return new ArrayList<>();
			}
			List<MenuDTO> routes = DB.sql.selectWrapper("key.sys.routes")
				.addPara("roleIds", roleIdsA)
				.list(MenuDTO.class);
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
		return SysCacheEnums.DEPT.get("byId:" + ValUtil.toStr(id), () -> DB.pojo.selectWrapper(Dept.class).eq("id", id).queryBean());
	}

	/**
	 * 获取部门id
	 *
	 * @param deptNames 部门名模糊查询
	 * @return 部门id
	 */
	public static String getDeptIds(String deptNames) {
		return SysCacheEnums.DEPT.get("idByName:" + deptNames, () -> {
			List<String> names = Func.toStrList(deptNames);
			return DB.pojo.selectWrapper(Dept.class).select(Dept::getId)
				.eq(Dept::getDeleted, 0)
				.ors(or -> names.forEach(name -> or.like(Post::getPostName, name)))
				.strValList().stream().collect(Collectors.joining(","));
		});
	}

	/**
	 * 获取部门名集合
	 *
	 * @param deptIds 主键集合
	 * @return 部门名
	 */
	public static List<String> getDeptNames(String deptIds) {
		return SysCacheEnums.DEPT.get("nameByid：" + deptIds, () ->
			DB.pojo.selectWrapper(Dept.class).select(Dept::getDeptName)
				.in(Dept::getId, deptIds)
				.eq(Dept::getDeleted, 0)
				.strValList());
	}

	/**
	 * 获取岗位
	 *
	 * @param id 主键
	 * @return
	 */
	public static Post getPost(Long id) {
		return SysCacheEnums.POST.get("byId:" + id, () -> DB.pojo.selectWrapper(Post.class).eq("id", id).queryBean());
	}

	/**
	 * 获取岗位id
	 *
	 * @param postNames 岗位名模糊查询
	 * @return
	 */
	public static String getPostIds(String postNames) {
		return SysCacheEnums.POST.get("idByName:" + postNames, () -> {
			List<String> names = Func.toStrList(postNames);
			return DB.pojo.selectWrapper(Post.class).select(Post::getId)
				.eq(Post::getDeleted, 0)
				.ors(or -> names.forEach(name -> or.like(Post::getPostName, name)))
				.strValList().stream().collect(Collectors.joining(","));
		});
	}

	/**
	 * 获取岗位名集合
	 *
	 * @param postIds 主键集合
	 * @return 岗位名
	 */
	public static List<String> getPostNames(String postIds) {
		return SysCacheEnums.POST.get("nameById：" + postIds, () ->
			DB.pojo.selectWrapper(Post.class).select( Post::getPostName)
				.in(Post::getId, postIds)
				.eq(Post::getDeleted, 0)
				.strValList());
	}

	/**
	 * 获取角色
	 *
	 * @param id 主键
	 * @return Role
	 */
	public static Role getRole(Long id) {
		return SysCacheEnums.ROLE.get("byId:" + id, () -> DB.pojo.selectWrapper(Role.class).eq(Role::getId, id).queryBean());
	}

	/**
	 * 获取角色id
	 *
	 * @param roleNames 角色名
	 * @return
	 */
	public static String getRoleIds(String roleNames) {
		return SysCacheEnums.ROLE.get("idByName：" + roleNames, () ->
			DB.pojo.selectWrapper(Role.class).select(Role::getId)
				.in(Role::getRoleName, roleNames)
				.eq(Role::getDeleted, 0)
				.strValList()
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
		return SysCacheEnums.ROLE.get("nameById：" + roleIds, () ->
			DB.pojo.selectWrapper(Role.class).select(Role::getRoleName)
				.in(Role::getId, roleIds)
				.eq(Role::getDeleted, 0)
				.strValList());
	}

	/**
	 * 获取角色别名集合
	 *
	 * @param roleIds 主键集合
	 * @return 角色别名
	 */
	public static List<String> getRoleAlias(String roleIds) {
		return SysCacheEnums.ROLE.get("alias.id:" + roleIds, () ->
			DB.pojo.selectWrapper(Role.class).select(Role::getRoleAlias)
				.in(Role::getId, roleIds)
				.eq(Role::getDeleted, 0)
				.strValList());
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
		return SysCacheEnums.USER.get("byId:" + userId, () -> DB.pojo.selectWrapper(User.class).eq(User::getId, userId).queryBean());
	}

	/**
	 * 获取用户
	 *
	 * @param userId 用户id
	 * @return
	 */
	public static AuthUserInfo getUserInfo(Long userId, String userType) {
		final String  userEnumName = UserEnum.valOf(userType).getName();
		return SysCacheEnums.USER.get("userInfo:" + userEnumName + ":" + userId, () -> {
			final User user = getUser(userId);
			List<String> roleAlias = getRoleAlias(user.getRoleId());

			final SqlQuery sqlQuery = DB.sql.selectWrapper("key.menu.buttons");
			if(!AuthUtil.isAdministrator(roleAlias)){
				sqlQuery.addPara("roles", user.getRoleId());
			}
			final List<String> permissions = sqlQuery.list(Menu.class)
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
			return userInfoDto;
		});
	}

	/**
	 * 获取用户
	 *
	 * @param account 账号名
	 * @return
	 */
	public static User getUser(String account) {
		return getUser(getUserId(account));
	}

	/**
	 * 获取用户
	 *
	 * @param account 账号名
	 * @return
	 */
	public static Long getUserId(String account) {
		return SysCacheEnums.USER.get("idByAccount:" + account, () ->
			DB.pojo.selectWrapper(User.class).select(User::getId).eq(User::getAccount, account)
				.eq(User::getDeleted, Const.DlzConstant.DB_NOT_DELETED)
				.longVal());
	}
}

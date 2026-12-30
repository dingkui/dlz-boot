package com.dlz.boot.app.sys.system.service.impl;

import com.dlz.boot.app.comm.constant.Const;
import com.dlz.boot.app.sys.system.entity.Role;
import com.dlz.boot.app.sys.system.entity.RoleMenu;
import com.dlz.boot.app.sys.system.entity.RoleScope;
import com.dlz.boot.app.sys.system.service.IRoleService;
import com.dlz.boot.app.sys.system.vo.RoleVO;
import com.dlz.boot.app.sys.system.wrapper.RoleWrapper;
import com.dlz.boot.base.auth.constant.RoleConstant;
import com.dlz.boot.base.auth.util.AuthUtil;
import com.dlz.boot.base.util.function.Func;
import com.dlz.db.DB;
import com.dlz.db.wrapper.PojoQuery;
import com.dlz.kit.exception.ValidateException;
import com.dlz.kit.util.StringUtils;
import com.dlz.kit.util.ValUtil;
import com.dlz.kit.util.tree.TreeComm;
import com.dlz.kit.util.tree.TreeUtil;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotEmpty;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static com.dlz.boot.app.comm.constant.Const.DlzConstant.API_SCOPE_CATEGORY;
import static com.dlz.boot.app.comm.constant.Const.DlzConstant.DATA_SCOPE_CATEGORY;

/**
 * 服务实现类
 *
 * @author dk
 */
@Service
@Validated
@AllArgsConstructor
public class RoleServiceImpl implements IRoleService {

	@Override
	public List<TreeComm> tree() {
		List<String> userRole = AuthUtil.getUserRole();
		String excludeRole = null;
		if (!userRole.contains(RoleConstant.ADMINISTRATOR)) {
			excludeRole = RoleConstant.ADMINISTRATOR;
		}
		return TreeUtil.toTree(DB.sql.selectWrapper("key.role.list").addPara("excludeRole", excludeRole).queryList(TreeComm.class));
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean grant(@NotEmpty List<Long> roleIds, List<Long> menuIds, List<Long> dataScopeIds, List<Long> apiScopeIds) {
		return grantRoleMenu(roleIds, menuIds) && grantDataScope(roleIds, dataScopeIds) && grantApiScope(roleIds, apiScopeIds);
	}

	private boolean grantRoleMenu(List<Long> roleIds, List<Long> menuIds) {
		// 防止越权配置管理员角色
		long adminCount = DB.pojo.selectWrapper(Role.class).eq(Role::getRoleAlias, RoleConstant.ADMINISTRATOR).in(Role::getId, roleIds).count();
		if (!AuthUtil.isAdministrator() && adminCount > 0) {
			throw new ValidateException("无权配置管理员角色!");
		}
		// 删除角色配置的菜单集合
		DB.pojo.deleteWrapper(RoleMenu.class).in(RoleMenu::getRoleId, roleIds).execute();
		// 组装配置
		List<RoleMenu> roleMenus = new ArrayList<>();
		roleIds.forEach(roleId -> menuIds.forEach(menuId -> {
			RoleMenu roleMenu = new RoleMenu();
			roleMenu.setRoleId(roleId);
			roleMenu.setMenuId(menuId);
			roleMenus.add(roleMenu);
		}));
		// 新增配置
		DB.batch.insert(roleMenus);
		// 递归设置下属角色菜单集合
		recursionRoleMenu(roleIds, menuIds);
		return true;
	}

	private void recursionRoleMenu(List<Long> roleIds, List<Long> menuIds) {
		roleIds.forEach(roleId -> DB.pojo.selectWrapper(Role.class).eq(Role::getParentId, roleId).queryBeanList().forEach(role -> {
			List<RoleMenu> roleMenuList = DB.pojo.selectWrapper(RoleMenu.class).eq(RoleMenu::getRoleId, role.getId()).queryBeanList();
			// 子节点过滤出父节点删除的菜单集合
			List<Long> collectRoleMenuIds = roleMenuList.stream().map(RoleMenu::getMenuId).filter(menuId -> !menuIds.contains(menuId)).collect(Collectors.toList());
			if (collectRoleMenuIds.size() > 0) {
				// 删除子节点权限外的菜单集合
				DB.pojo.deleteWrapper(RoleMenu.class).eq(RoleMenu::getRoleId, role.getId()).in(RoleMenu::getMenuId, collectRoleMenuIds).execute();
				// 递归设置下属角色菜单集合
				recursionRoleMenu(Collections.singletonList(role.getId()), menuIds);
			}
		}));
	}

	private boolean grantDataScope(List<Long> roleIds, List<Long> dataScopeIds) {
		// 删除角色配置的数据权限集合
		DB.pojo.deleteWrapper(RoleScope.class).eq(RoleScope::getScopeCategory, DATA_SCOPE_CATEGORY).in(RoleScope::getRoleId, roleIds).execute();
		// 组装配置
		List<RoleScope> roleDataScopes = new ArrayList<>();
		roleIds.forEach(roleId -> dataScopeIds.forEach(scopeId -> {
			RoleScope roleScope = new RoleScope();
			roleScope.setScopeCategory(DATA_SCOPE_CATEGORY);
			roleScope.setRoleId(roleId);
			roleScope.setScopeId(scopeId);
			roleDataScopes.add(roleScope);
		}));
		// 新增配置
		DB.batch.insert(roleDataScopes);
		return true;
	}

	private boolean grantApiScope(List<Long> roleIds, List<Long> apiScopeIds) {
		// 删除角色配置的接口权限集合
		DB.pojo.deleteWrapper(RoleScope.class).eq(RoleScope::getScopeCategory, API_SCOPE_CATEGORY).in(RoleScope::getRoleId, roleIds).execute();
		// 组装配置
		List<RoleScope> roleApiScopes = new ArrayList<>();
		roleIds.forEach(roleId -> apiScopeIds.forEach(scopeId -> {
			RoleScope roleScope = new RoleScope();
			roleScope.setScopeCategory(API_SCOPE_CATEGORY);
			roleScope.setScopeId(scopeId);
			roleScope.setRoleId(roleId);
			roleApiScopes.add(roleScope);
		}));
		// 新增配置
		DB.batch.insert(roleApiScopes);
		return true;
	}

	@Override
	public boolean submit(Role role) {
		if (!AuthUtil.isAdministrator()) {
			if (ValUtil.toStr(role.getRoleAlias()).equals(RoleConstant.ADMINISTRATOR)) {
				throw new ValidateException("无权限创建超管角色！");
			}
		}
		if (StringUtils.isEmpty(role.getParentId())) {
			role.setParentId(Const.DlzConstant.TOP_PARENT_ID);
		}
		if (role.getParentId() > 0) {
//			Role parent = DB.pojo.selectById(Role.class,role.getParentId());
			if (ValUtil.toLongZero(role.getParentId()) == ValUtil.toLongZero(role.getId())) {
				throw new ValidateException("父节点不可选择自身!");
			}
		}
		role.setDeleted(Const.DlzConstant.DB_NOT_DELETED);
		return DB.pojo.save(role)!=null;
	}

	@Override
	public List<RoleVO> search(String roleName, Long parentId) {
		final PojoQuery<Role> query = DB.pojo.selectWrapper(Role.class);
		if (StringUtils.isNotEmpty(roleName)) {
			query.like(Role::getRoleName, roleName);
		}
		if (StringUtils.isNotEmpty(parentId) && parentId > 0L) {
			query.eq(Role::getParentId, parentId);
		}
		return RoleWrapper.build().listNodeVO(query.queryBeanList());
	}

	@Override
	public boolean removeRole(String ids) {
        long cnt = DB.pojo.selectWrapper(Role.class).in(Role::getParentId, Func.toLongList(ids)).count();
		if (cnt > 0) {
			throw new ValidateException("请先删除子节点!");
		}
		return DB.pojo.deleteByIds(Role.class,ids)>0;
	}

}

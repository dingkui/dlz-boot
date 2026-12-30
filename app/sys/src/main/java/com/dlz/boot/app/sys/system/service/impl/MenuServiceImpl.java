package com.dlz.boot.app.sys.system.service.impl;

import com.dlz.boot.app.comm.constant.Const;
import com.dlz.boot.app.sys.system.dto.MenuDTO;
import com.dlz.boot.app.sys.system.entity.Menu;
import com.dlz.boot.app.sys.system.entity.RoleMenu;
import com.dlz.boot.app.sys.system.entity.RoleScope;
import com.dlz.boot.app.sys.system.entity.TopMenuSetting;
import com.dlz.boot.app.sys.system.service.IMenuService;
import com.dlz.boot.app.sys.system.vo.MenuVO;
import com.dlz.boot.app.sys.system.wrapper.MenuWrapper;
import com.dlz.boot.base.api.Kv;
import com.dlz.boot.base.auth.model.TokenUser;
import com.dlz.boot.base.auth.util.AuthUtil;
import com.dlz.boot.base.util.function.Func;
import com.dlz.boot.base.util.text.StringUtil;
import com.dlz.db.DB;
import com.dlz.db.model.Order;
import com.dlz.db.wrapper.PojoQuery;
import com.dlz.db.wrapper.SqlQuery;
import com.dlz.kit.exception.ValidateException;
import com.dlz.kit.util.StringUtils;
import com.dlz.kit.util.ValUtil;
import com.dlz.kit.util.tree.TreeComm;
import com.dlz.kit.util.tree.TreeUtil;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 服务实现类
 *
 * @author dk
 */
@Service
@AllArgsConstructor
public class MenuServiceImpl implements IMenuService {

    private final static String PARENT_ID = "parentId";
    private final static Integer MENU_CATEGORY = 1;

    @Override
    public List<MenuVO> lazyList(Long parentId, Map<String, Object> param) {
        if (StringUtils.isEmpty(ValUtil.toStr(param.get(PARENT_ID)))) {
            parentId = null;
        }
        return DB.sql.selectWrapper("key.menu.lazyList")
                .addParas(param)
                .addPara("parentId", parentId)
                .queryList(MenuVO.class);
    }

    @Override
    public List<MenuVO> lazyMenuList(Long parentId, Map<String, Object> param) {
        if (StringUtils.isEmpty(ValUtil.toStr(param.get(PARENT_ID)))) {
            parentId = null;
        }
        return DB.sql.selectWrapper("key.menu.lazyMenuList")
                .addParas(param)
                .addPara("parentId", parentId)
                .queryList(MenuVO.class);
    }

    public List<Menu> roleMenu(String roleIds, Long topMenuId) {
        final SqlQuery sqlQuery = DB.sql.selectWrapper("key.menu.roleMenu");
        if (StringUtil.isNotEmpty(roleIds)) {
            sqlQuery.addPara("roleId", roleIds);
        }
        if (topMenuId != null) {
            sqlQuery.addPara("topMenuId", topMenuId);
        }
        return sqlQuery.addPara("topMenuId", topMenuId).queryList(Menu.class);
    }

    @Override
    public List<MenuVO> routes(String roleId, Long topMenuId) {
        if (StringUtil.isBlank(roleId)) {
            return null;
        }
        List<Menu> allMenus = DB.pojo.selectWrapper(Menu.class)
                .eq(Menu::getDeleted, 0)
                .eq(Menu::getCategory, 1)
                .queryBeanList();
        List<Menu> roleMenus;
        // 超级管理员并且不是顶部菜单请求则返回全部菜单
        if (AuthUtil.isAdministrator() && StringUtils.isEmpty(topMenuId)) {
            roleMenus = allMenus;
        }
        // 非超级管理员并且不是顶部菜单请求则返回对应角色权限菜单
        else if (!AuthUtil.isAdministrator() && StringUtils.isEmpty(topMenuId)) {
            roleMenus = tenantPackageMenu(roleMenu(roleId, null));
        }
        // 顶部菜单请求返回对应角色权限菜单
        else {
            // 角色配置对应菜单
            List<Menu> roleIdMenus = roleMenu(roleId, null);
            // 反向递归角色菜单所有父级
            List<Menu> routes = new LinkedList<>(roleIdMenus);
            roleIdMenus.forEach(roleMenu -> recursion(allMenus, routes, roleMenu));
            // 顶部配置对应菜单
            List<Menu> topIdMenus = roleMenu(null, topMenuId);
            // 筛选匹配角色对应的权限菜单
            roleMenus = topIdMenus.stream().filter(x ->
                    routes.stream().anyMatch(route -> route.getId().longValue() == x.getId().longValue())
            ).collect(Collectors.toList());
        }
        return buildRoutes(allMenus, roleMenus);
    }

    private List<MenuVO> buildRoutes(List<Menu> allMenus, List<Menu> roleMenus) {
        List<Menu> routes = new LinkedList<>(roleMenus);
        roleMenus.forEach(roleMenu -> recursion(allMenus, routes, roleMenu));
        routes.sort(Comparator.comparing(Menu::getSort));
        MenuWrapper menuWrapper = new MenuWrapper();
        List<Menu> collect = routes.stream().filter(x -> Objects.equals(x.getCategory(), 1)).collect(Collectors.toList());
        return menuWrapper.listNodeVO(collect);
    }

    private void recursion(List<Menu> allMenus, List<Menu> routes, Menu roleMenu) {
        Optional<Menu> menu = allMenus.stream().filter(x -> Objects.equals(x.getId(), roleMenu.getParentId())).findFirst();
        if (menu.isPresent() && !routes.contains(menu.get())) {
            routes.add(menu.get());
            recursion(allMenus, routes, menu.get());
        }
    }

    @Override
    public List<MenuVO> buttons(String roleId) {
        final SqlQuery sqlQuery = DB.sql.selectWrapper("key.menu.buttons");
        if(!AuthUtil.isAdministrator()){
            sqlQuery.addPara("roles", roleId);
        }
        List<Menu> buttons = sqlQuery.queryList(Menu.class);
        MenuWrapper menuWrapper = new MenuWrapper();
        return menuWrapper.listNodeVO(buttons);
    }

    @Override
    public List<String> rights() {
        final SqlQuery sqlQuery = DB.sql.selectWrapper("key.menu.rights");
        if (!AuthUtil.isAdministrator()) {
            sqlQuery.addPara("roles", AuthUtil.getUser().getRoleId());
        }
        return sqlQuery.queryStrList();
    }

    @Override
    public List<TreeComm> tree(String category) {
        final SqlQuery sqlQuery = DB.sql.selectWrapper("key.menu.tree");
        if (StringUtil.isNotEmpty(category)) {
            sqlQuery.addPara("category", category);
        }
        return TreeUtil.toTree(sqlQuery.sort(Order.asc("sort")).queryList(TreeComm.class));
    }

    /**
     * 租户菜单权限自定义筛选
     */
    private List<Menu> tenantPackageMenu(List<Menu> menu) {
        return menu;
    }

    @Override
    public List<TreeComm> grantDataScopeTree(TokenUser user) {
        return TreeUtil.toTree(DB.sql.selectWrapper("key.menu.grantDataScopeTree").queryList(TreeComm.class));
    }

    @Override
    public List<TreeComm> grantApiScopeTree(TokenUser user) {
        return TreeUtil.toTree(DB.sql.selectWrapper("key.menu.grantApiScopeTree").queryList(TreeComm.class));
    }

    @Override
    public List<String> roleTreeKeys(String roleIds) {
        List<RoleMenu> roleMenus = DB.pojo.selectWrapper(RoleMenu.class).in(RoleMenu::getRoleId, Func.toLongList(roleIds)).queryBeanList();
        return roleMenus.stream().map(roleMenu -> ValUtil.toStr(roleMenu.getMenuId())).collect(Collectors.toList());
    }

    @Override
    public List<String> topTreeKeys(String topMenuIds) {
        List<TopMenuSetting> settings = DB.pojo.selectWrapper(TopMenuSetting.class)
                .in(TopMenuSetting::getTopMenuId, topMenuIds)
                .queryBeanList();
        return settings.stream().map(setting -> ValUtil.toStr(setting.getMenuId())).collect(Collectors.toList());
    }

    @Override
    public List<String> dataScopeTreeKeys(String roleIds) {
        List<RoleScope> roleScopes = DB.pojo.selectWrapper(RoleScope.class)
				.eq(RoleScope::getScopeCategory, Const.DlzConstant.DATA_SCOPE_CATEGORY)
				.in(RoleScope::getRoleId, roleIds)
				.queryBeanList();
        return roleScopes.stream().map(roleScope -> ValUtil.toStr(roleScope.getScopeId())).collect(Collectors.toList());
    }

    @Override
    public List<String> apiScopeTreeKeys(String roleIds) {
        List<RoleScope> roleScopes = DB.pojo.selectWrapper(RoleScope.class)
				.eq(RoleScope::getScopeCategory, Const.DlzConstant.API_SCOPE_CATEGORY)
				.in(RoleScope::getRoleId, roleIds)
				.queryBeanList();
        return roleScopes.stream().map(roleScope -> ValUtil.toStr(roleScope.getScopeId())).collect(Collectors.toList());
    }

    @Override
    public List<Kv> authRoutes(String roleIds) {
        List<MenuDTO> routes = DB.sql.selectWrapper("key.menu.authRoutes").addPara("roles", roleIds).queryList(MenuDTO.class);
        List<Kv> list = new ArrayList<>();
        routes.forEach(route -> list.add(Kv.create().set(route.getPath(), Kv.create().set("authority", Func.toStrArray(route.getAlias())))));
        return list;
    }

    @Override
    public boolean removeMenu(String ids) {
        long cnt = DB.pojo.selectWrapper(Menu.class).in(Menu::getParentId, ids).count();
        if (cnt > 0) {
            throw new ValidateException("请先删除子节点!");
        }
        return DB.pojo.deleteByIds(Menu.class, ids) > 0;
    }

    @Override
    public boolean submit(Menu menu) {
        final PojoQuery<Menu> menuQueryWrapper = DB.pojo.selectWrapper(Menu.class);
        if (menu.getId() != null) {
            menuQueryWrapper.ne(Menu::getId, menu.getId());
        }
        menuQueryWrapper.ors(a->a
                .eq(Menu::getCode, menu.getCode())
                .ands(s->s.eq(Menu::getName, menu.getName()).eq(Menu::getCategory, MENU_CATEGORY))
        );
        long cnt = menuQueryWrapper.count();
        if (cnt > 0) {
            throw new ValidateException("菜单名或编号已存在!");
        }
        if (menu.getParentId() == null && menu.getId() == null) {
            menu.setParentId(Const.DlzConstant.TOP_PARENT_ID);
        }
        if (menu.getParentId() != null && menu.getId() == null) {
            Menu parentMenu = DB.pojo.selectById(Menu.class, menu.getParentId());
            if (parentMenu != null && parentMenu.getCategory() != 1) {
                throw new ValidateException("父节点只可选择菜单类型!");
            }
        }
        menu.setDeleted(Const.DlzConstant.DB_NOT_DELETED);
        return DB.pojo.save(menu)!=null;
    }

}

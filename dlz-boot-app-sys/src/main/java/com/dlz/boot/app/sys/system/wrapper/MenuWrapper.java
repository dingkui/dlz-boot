package com.dlz.boot.app.sys.system.wrapper;

import com.dlz.boot.app.comm.constant.Const;
import com.dlz.boot.app.sys.system.cache.DictCache;
import com.dlz.boot.app.sys.system.cache.SysCache;
import com.dlz.boot.app.sys.system.entity.Menu;
import com.dlz.boot.app.sys.system.vo.MenuVO;
import com.dlz.boot.base.api.BaseEntityWrapper;
import com.dlz.boot.base.util.bean.BeanUtil;
import com.dlz.kit.util.ValUtil;
import com.dlz.kit.util.tree.TreeUtil;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 包装类,返回视图层所需的字段
 *
 * @author dk
 */
public class MenuWrapper extends BaseEntityWrapper<Menu, MenuVO> {

	public static MenuWrapper build() {
		return new MenuWrapper();
	}

	@Override
	public MenuVO entityVO(Menu menu) {
		MenuVO menuVO = Objects.requireNonNull(BeanUtil.copy(menu, MenuVO.class));
		if (Objects.equals(menu.getParentId(), Const.DlzConstant.TOP_PARENT_ID)) {
			menuVO.setParentName(Const.DlzConstant.TOP_PARENT_NAME);
		} else {
			Menu parent = SysCache.getMenu(menu.getParentId());
			menuVO.setParentName(parent.getName());
		}
		String category = DictCache.MENU_CATEGORY.getValue(ValUtil.toInt(menuVO.getCategory()));
		String action = DictCache.BUTTON_FUNC.getValue(ValUtil.toInt(menuVO.getAction(),1));
		String open = DictCache.YES_NO.getValue(ValUtil.toInt(menuVO.getIsOpen()));
		menuVO.setCategoryName(category);
		menuVO.setActionName(action);
		menuVO.setIsOpenName(open);
		return menuVO;
	}

	public List<MenuVO> listNodeVO(List<Menu> list) {
		List<MenuVO> collect = list.stream().map(menu -> BeanUtil.copy(menu, MenuVO.class)).collect(Collectors.toList());
		return TreeUtil.toTree(collect);
	}

	public List<MenuVO> listNodeLazyVO(List<MenuVO> list) {
		return TreeUtil.toTree(list);
	}

}

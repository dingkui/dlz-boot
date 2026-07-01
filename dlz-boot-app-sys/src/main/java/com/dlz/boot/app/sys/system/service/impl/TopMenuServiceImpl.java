package com.dlz.boot.app.sys.system.service.impl;

import com.dlz.boot.app.sys.system.entity.TopMenuSetting;
import com.dlz.boot.app.sys.system.service.ITopMenuService;
import com.dlz.db.modal.DB;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotEmpty;
import java.util.ArrayList;
import java.util.List;

/**
 * 顶部菜单表 服务实现类
 *
 * @author dk
 */
@Service
@AllArgsConstructor
public class TopMenuServiceImpl implements ITopMenuService {


	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean grant(@NotEmpty List<Long> topMenuIds, @NotEmpty List<Long> menuIds) {
		// 删除顶部菜单配置的菜单集合
		DB.Pojo.deleteW(TopMenuSetting.class).in(TopMenuSetting::getTopMenuId, topMenuIds).execute();
		// 组装配置
		List<TopMenuSetting> menuSettings = new ArrayList<>();
		topMenuIds.forEach(topMenuId -> menuIds.forEach(menuId -> {
			TopMenuSetting menuSetting = new TopMenuSetting();
			menuSetting.setTopMenuId(topMenuId);
			menuSetting.setMenuId(menuId);
			menuSettings.add(menuSetting);
		}));
		// 新增配置
		DB.Batch.pojoInsert(menuSettings);
		return true;
	}
}

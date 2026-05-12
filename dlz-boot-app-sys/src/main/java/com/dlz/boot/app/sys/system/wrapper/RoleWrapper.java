package com.dlz.boot.app.sys.system.wrapper;

import com.dlz.boot.app.comm.constant.Const;
import com.dlz.boot.app.sys.system.cache.SysCache;
import com.dlz.boot.app.sys.system.entity.Role;
import com.dlz.boot.app.sys.system.vo.RoleVO;
import com.dlz.boot.base.api.BaseEntityWrapper;
import com.dlz.boot.base.util.bean.BeanUtil;
import com.dlz.kit.util.tree.TreeUtil;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 包装类,返回视图层所需的字段
 *
 * @author dk
 */
public class RoleWrapper extends BaseEntityWrapper<Role, RoleVO> {

	public static RoleWrapper build() {
		return new RoleWrapper();
	}

	@Override
	public RoleVO entityVO(Role role) {
		RoleVO roleVO = Objects.requireNonNull(BeanUtil.copy(role, RoleVO.class));
		if (Objects.equals(role.getParentId(), Const.DlzConstant.TOP_PARENT_ID)) {
			roleVO.setParentName(Const.DlzConstant.TOP_PARENT_NAME);
		} else {
			Role parent = SysCache.getRole(role.getParentId());
			roleVO.setParentName(parent.getRoleName());
		}
		return roleVO;
	}


	public List<RoleVO> listNodeVO(List<Role> list) {
		List<RoleVO> collect = list.stream().map(this::entityVO).collect(Collectors.toList());
		return TreeUtil.toTree(collect);
	}

}

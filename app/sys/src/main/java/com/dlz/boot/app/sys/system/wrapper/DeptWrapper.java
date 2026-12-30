package com.dlz.boot.app.sys.system.wrapper;

import com.dlz.boot.app.comm.constant.Const;
import com.dlz.boot.app.sys.system.cache.DictCache;
import com.dlz.boot.app.sys.system.cache.SysCache;
import com.dlz.boot.app.sys.system.entity.Dept;
import com.dlz.boot.app.sys.system.vo.DeptVO;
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
public class DeptWrapper extends BaseEntityWrapper<Dept, DeptVO> {

	public static DeptWrapper build() {
		return new DeptWrapper();
	}

	@Override
	public DeptVO entityVO(Dept dept) {
		DeptVO deptVO = Objects.requireNonNull(BeanUtil.copy(dept, DeptVO.class));
		if (Objects.equals(dept.getParentId(), Const.DlzConstant.TOP_PARENT_ID)) {
			deptVO.setParentName(Const.DlzConstant.TOP_PARENT_NAME);
		} else {
			Dept parent = SysCache.getDept(dept.getParentId());
			deptVO.setParentName(parent.getDeptName());
		}
		String category = DictCache.ORG_CATEGORY.getValue(dept.getDeptCategory());
		deptVO.setDeptCategoryName(category);
		return deptVO;
	}

	public List<DeptVO> listNodeVO(List<Dept> list) {
		List<DeptVO> collect = list.stream().map(dept -> {
			DeptVO deptVO = BeanUtil.copy(dept, DeptVO.class);
			String category = DictCache.ORG_CATEGORY.getValue(dept.getDeptCategory());
			Objects.requireNonNull(deptVO).setDeptCategoryName(category);
			return deptVO;
		}).collect(Collectors.toList());
		return TreeUtil.toTree(collect);
	}

	public List<DeptVO> listNodeLazyVO(List<DeptVO> list) {
		List<DeptVO> collect = list.stream().peek(dept -> {
			String category = DictCache.ORG_CATEGORY.getValue(dept.getDeptCategory());
			Objects.requireNonNull(dept).setDeptCategoryName(category);
		}).collect(Collectors.toList());
		return TreeUtil.toTree(collect);
	}

}

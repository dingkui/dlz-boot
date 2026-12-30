package com.dlz.boot.app.sys.system.service.impl;

import com.dlz.boot.app.comm.constant.Const;
import com.dlz.boot.app.sys.system.cache.SysCache;
import com.dlz.boot.app.sys.system.cache.SysCacheEnums;
import com.dlz.boot.app.sys.system.entity.Dept;
import com.dlz.boot.app.sys.system.service.IDeptService;
import com.dlz.boot.app.sys.system.vo.DeptVO;
import com.dlz.boot.app.sys.system.wrapper.DeptWrapper;
import com.dlz.boot.base.auth.util.AuthUtil;
import com.dlz.boot.base.util.function.Func;
import com.dlz.db.DB;
import com.dlz.db.wrapper.PojoQuery;
import com.dlz.kit.consts.Str;
import com.dlz.kit.exception.ValidateException;
import com.dlz.kit.util.StringUtils;
import com.dlz.kit.util.ValUtil;
import com.dlz.kit.util.tree.TreeComm;
import com.dlz.kit.util.tree.TreeUtil;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 服务实现类
 *
 * @author dk
 */
@Service
public class DeptServiceImpl implements IDeptService {
	private static final String PARENT_ID = "parentId";

	@Override
	public List<DeptVO> lazyList(Long parentId, Map<String, Object> param) {
		// 判断点击搜索但是没有查询条件的情况
		if (StringUtils.isEmpty(param.get(PARENT_ID)) && param.size() == 1) {
			parentId = 0L;
		}
		// 判断数据权限控制,非超管角色只可看到本级及以下数据
		if (ValUtil.toLongZero(parentId) == 0L && !AuthUtil.isAdministrator()) {
			Long deptId = Func.firstLong(AuthUtil.getDeptId());
			Dept dept = SysCache.getDept(deptId);
			if (dept.getParentId() != 0) {
				parentId = dept.getParentId();
			}
		}
		// 判断点击搜索带有查询条件的情况
		if (StringUtils.isEmpty(param.get(PARENT_ID)) && param.size() > 1 && ValUtil.toLongZero(parentId) == 0L) {
			parentId = null;
		}
		return DB.sql.selectWrapper("key.dept.lazyList")
				.addPara("parentId", parentId)
				.addParas(param)
				.queryList(DeptVO.class);
	}

	@Override
	public List<TreeComm> tree() {
		return TreeUtil.toTree(DB.sql.selectWrapper("key.dept.tree").queryList(TreeComm.class));
	}

	@Override
	public List<TreeComm> lazyTree(Long parentId) {
		return TreeUtil.toTree(DB.sql.selectWrapper("key.dept.lazyTree").addPara("parentId", parentId).queryList(TreeComm.class));
	}

	@Override
	public String getDeptIds(String deptNames) {
		List<Dept> deptList = DB.pojo.selectWrapper(Dept.class).in(Dept::getDeptName, Func.toStrList(deptNames)).queryBeanList();
		if (deptList != null && deptList.size() > 0) {
			return deptList.stream().map(dept -> ValUtil.toStr(dept.getId())).distinct().collect(Collectors.joining(","));
		}
		return null;
	}

	@Override
	public String getDeptIdsByFuzzy(String deptNames) {
		final PojoQuery<Dept> queryWrapper = DB.pojo.selectWrapper(Dept.class);
		queryWrapper.ors(wrapper -> {
			List<String> names = Func.toStrList(deptNames);
			names.forEach(name -> wrapper.like(Dept::getDeptName, name));
		});
		List<Dept> deptList = queryWrapper.queryBeanList();
		if (deptList != null && deptList.size() > 0) {
			return deptList.stream().map(dept -> ValUtil.toStr(dept.getId())).distinct().collect(Collectors.joining(","));
		}
		return null;
	}

	@Override
	public List<String> getDeptNames(String deptIds) {
		return DB.pojo.selectWrapper(Dept.class).select(Dept::getDeptName).in(Dept::getId, deptIds).queryStrList();
	}

	@Override
	public List<Dept> getDeptChild(Long deptId) {
		return DB.pojo.selectWrapper(Dept.class).like(Dept::getAncestors, deptId).queryBeanList();
	}

	@Override
	public boolean removeDept(String ids) {
        long cnt = DB.pojo.selectWrapper(Dept.class).in(Dept::getParentId, ids).count();
		if (cnt > 0) {
			throw new ValidateException("请先删除子节点!");
		}
		boolean removed = DB.pojo.deleteByIds(Dept.class, ids) > 0;
		if (removed) {
			SysCacheEnums.DEPT.clear();
		}
		return removed;
	}

	@Override
	public boolean submit(Dept dept) {
		if (StringUtils.isEmpty(dept.getParentId())) {
			dept.setParentId(Const.DlzConstant.TOP_PARENT_ID);
			dept.setAncestors(String.valueOf(Const.DlzConstant.TOP_PARENT_ID));
		}
		if (dept.getParentId() > 0) {
			Dept parent = DB.pojo.selectById(Dept.class,dept.getParentId());
			if (ValUtil.toLongZero(dept.getParentId()) == ValUtil.toLongZero(dept.getId())) {
				throw new ValidateException("父节点不可选择自身!");
			}
			String ancestors = parent.getAncestors() +  Str.COMMA + dept.getParentId();
			dept.setAncestors(ancestors);
		}
		dept.setDeleted(Const.DlzConstant.DB_NOT_DELETED);
		boolean saved = DB.pojo.save(dept) != null;
		if (saved) {
			SysCacheEnums.DEPT.clear();
		}
		return saved;
	}

	@Override
	public List<DeptVO> search(String deptName, Long parentId) {
		final PojoQuery<Dept> queryWrapper = DB.pojo.selectWrapper(Dept.class);
		if (StringUtils.isNotEmpty(deptName)) {
			queryWrapper.like(Dept::getDeptName, deptName);
		}
		if (StringUtils.isNotEmpty(parentId) && parentId > 0L) {
			queryWrapper.eq(Dept::getParentId, parentId);
		}
		List<Dept> deptList = queryWrapper.queryBeanList();
		return DeptWrapper.build().listNodeVO(deptList);
	}

}

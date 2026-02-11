package com.dlz.boot.app.sys.system.controller;

import com.dlz.boot.app.comm.base.BaseController;
import com.dlz.boot.app.sys.auth.aspect.PreAuth;
import com.dlz.boot.app.sys.auth.aspect.RoleConstant;
import com.dlz.boot.app.sys.system.cache.DictCache;
import com.dlz.boot.app.sys.system.cache.SysCache;
import com.dlz.boot.app.sys.system.entity.Dept;
import com.dlz.boot.app.sys.system.entity.User;
import com.dlz.boot.app.sys.system.service.IDeptService;
import com.dlz.boot.app.sys.system.vo.DeptVO;
import com.dlz.boot.app.sys.system.wrapper.DeptWrapper;
import com.dlz.boot.comm.api.R;
import com.dlz.boot.comm.constant.Const;
import com.dlz.boot.comm.support.Kv;
import com.dlz.boot.comm.utils.Func;
import com.dlz.boot.core.secure.TokenUser;
import com.dlz.comm.cache.CacheHolder;
import com.dlz.comm.util.StringUtils;
import com.dlz.comm.util.tree.TreeComm;
import com.dlz.db.modal.DB;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.*;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 控制器
 *
 * @author dk
 */
@RestController
@AllArgsConstructor
@RequestMapping(Const.AppName.SYSTEM_NAME + "/dept")
@Api(value = "部门", tags = "部门")
@PreAuth(RoleConstant.IS_SYS_ADMIN)
public class DeptController extends BaseController {

	private final IDeptService deptService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入dept")
	public R<DeptVO> detail(Dept dept) {
		Dept detail = DB.Pojo.getById(Dept.class,dept.getId());
		return R.data(DeptWrapper.build().entityVO(detail));
	}

	/**
	 * 列表
	 */
	@GetMapping("/list")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "deptName", value = "部门名称", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "fullName", value = "部门全称", paramType = "query", dataType = "string")
	})
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "列表", notes = "传入dept")
	public R<List<DeptVO>> list(@ApiIgnore @RequestParam Map<String, Object> dept, TokenUser TokenUser) {
		List<Dept> list = mkQuery(Dept.class,null,dept).queryBeanList();
		return R.data(DeptWrapper.build().listNodeVO(list));
	}

	/**
	 * 懒加载列表
	 */
	@GetMapping("/lazy-list")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "deptName", value = "部门名称", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "fullName", value = "部门全称", paramType = "query", dataType = "string")
	})
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "懒加载列表", notes = "传入dept")
	public R<List<DeptVO>> lazyList(@ApiIgnore @RequestParam Map<String, Object> dept, Long parentId, TokenUser TokenUser) {
		List<DeptVO> list = deptService.lazyList(parentId, dept);
		return R.data(DeptWrapper.build().listNodeLazyVO(list));
	}

	/**
	 * 获取部门树形结构
	 */
	@GetMapping("/tree")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "树形结构", notes = "树形结构")
	public R<List<TreeComm>> tree(TokenUser TokenUser) {
		List<TreeComm> tree = deptService.tree();
		return R.data(tree);
	}

	/**
	 * 懒加载获取部门树形结构
	 */
	@GetMapping("/lazy-tree")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "懒加载树形结构", notes = "树形结构")
	public R<List<TreeComm>> lazyTree(Long parentId) {
		List<TreeComm> tree = deptService.lazyTree(parentId);
		return R.data(tree);
	}

	/**
	 * 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入dept")
	public R submit(@Valid @RequestBody Dept dept) {
		if (deptService.submit(dept)) {
			CacheHolder.clearAll();
			// 返回懒加载树更新节点所需字段
			Kv kv = Kv.create().set("id", String.valueOf(dept.getId()))
				.set("deptCategoryName", DictCache.ORG_CATEGORY.getValue(dept.getDeptCategory()));
			return R.data(kv);
		}
		return R.fail("操作失败");
	}

	/**
	 * 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		CacheHolder.clearAll();
		return R.status(deptService.removeDept(ids));
	}

	/**
	 * 下拉数据源
	 */
	@PreAuth(RoleConstant.PERMIT_ALL)
	@GetMapping("/select")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "下拉数据源", notes = "传入id集合")
	public R<List<Dept>> select(Long userId, String deptId) {
		if (StringUtils.isNotEmpty(userId)) {
			User user = SysCache.getUser(userId);
			deptId = user.getDeptId();
		}
		List<Dept> list = DB.Pojo.select(Dept.class).in(Dept::getId, Func.toLongList(deptId)).queryBeanList();
		return R.data(list);
	}


}

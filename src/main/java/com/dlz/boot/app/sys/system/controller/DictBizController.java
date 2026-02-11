package com.dlz.boot.app.sys.system.controller;

import com.dlz.boot.app.comm.base.BaseController;
import com.dlz.boot.app.comm.base.Query;
import com.dlz.boot.app.sys.system.cache.DictBizCache;
import com.dlz.boot.app.sys.system.cache.DictCache;
import com.dlz.boot.app.sys.system.cache.SysCacheEnums;
import com.dlz.boot.app.sys.system.entity.Dict;
import com.dlz.boot.app.sys.system.entity.DictBiz;
import com.dlz.boot.app.sys.system.service.IDictBizService;
import com.dlz.boot.app.sys.system.vo.Dict2VO;
import com.dlz.boot.app.sys.system.vo.DictBizVO;
import com.dlz.boot.app.sys.system.wrapper.DictBizWrapper;
import com.dlz.boot.comm.api.R;
import com.dlz.boot.comm.constant.Const;
import com.dlz.boot.comm.utils.BeanUtil;
import com.dlz.comm.util.tree.TreeComm;
import com.dlz.comm.util.tree.TreeUtil;
import com.dlz.db.modal.DB;
import com.dlz.db.modal.result.Page;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.*;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 控制器
 *
 * @author dk
 */
@RestController
@AllArgsConstructor
@RequestMapping(Const.AppName.SYSTEM_NAME + "/dict-biz")
@Api(value = "业务字典", tags = "业务字典")
public class DictBizController extends BaseController {

	private final IDictBizService dictService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入dict")
	public R<DictBizVO> detail(DictBiz dict) {
		DictBiz detail = DB.Pojo.select(DictBiz.class).eq(DictBiz::getId, dict.getId()).queryBean();
		return R.data(DictBizWrapper.build().entityVO(detail));
	}

	/**
	 * 列表
	 */
	@GetMapping("/list")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "code", value = "字典编号", paramType = "query", dataType = "string"),
			@ApiImplicitParam(name = "dictValue", value = "字典名称", paramType = "query", dataType = "string")
	})
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "列表", notes = "传入dict")
	public R<List<DictBizVO>> list(@ApiIgnore @RequestParam Map<String, Object> dict) {
		List<DictBiz> list = DB.Pojo.select(DictBiz.class).auto(dict).orderByAsc(DictBiz::getSort).queryBeanList();
		return R.data(DictBizWrapper.build().listNodeVO(list));
	}

	/**
	 * 顶级列表
	 */
	@GetMapping("/parent-list")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "code", value = "字典编号", paramType = "query", dataType = "string"),
			@ApiImplicitParam(name = "dictValue", value = "字典名称", paramType = "query", dataType = "string")
	})
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "列表", notes = "传入dict")
	public R<Page<DictBizVO>> parentList(@ApiIgnore @RequestParam Map<String, Object> dict, Query query) {
		return R.data(DB.Pojo.select(DictBiz.class)
				.eq(DictBiz::getParentId, Const.DlzConstant.TOP_PARENT_ID)
				.auto(dict)
				.page(query.toPage())
				.orderByAsc(DictBiz::getSort)
				.queryBeanPage()
				.cover(dictBiz -> DictBizWrapper.build().entityVO(dictBiz)));
	}

	/**
	 * 子列表
	 */
	@GetMapping("/child-list")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "code", value = "字典编号", paramType = "query", dataType = "string"),
			@ApiImplicitParam(name = "dictValue", value = "字典名称", paramType = "query", dataType = "string"),
			@ApiImplicitParam(name = "parentId", value = "字典名称", paramType = "query", dataType = "string")
	})
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "列表", notes = "传入dict")
	public R<List<DictBizVO>> childList(@ApiIgnore @RequestParam Map<String, Object> dict, @RequestParam(required = false, defaultValue = "-1") Long parentId) {
		if (parentId < 0) {
			return R.data(new ArrayList<>());
		}
		dict.remove("parentId");
		final DictBiz byId = DictBizCache.getById(parentId);
		List<DictBiz> list = DB.Pojo.select(DictBiz.class)
				.eq(DictBiz::getCode, byId.getCode())
				.ne(DictBiz::getId, parentId)
				.orderByAsc(DictBiz::getSort)
				.queryBeanList();
		return R.data(DictBizWrapper.build().listNodeVO(list));
	}

	/**
	 * 获取字典树形结构
	 */
	@GetMapping("/tree")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "树形结构", notes = "树形结构")
	public R<List<TreeComm>> tree() {
		List<TreeComm> tree = dictService.tree();
		return R.data(tree);
	}

	/**
	 * 获取字典树形结构
	 */
	@GetMapping("/parent-tree")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "树形结构", notes = "树形结构")
	public R<List<TreeComm>> parentTree() {
		List<TreeComm> tree = dictService.parentTree();
		return R.data(tree);
	}

	/**
	 * 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入dict")
	public R submit(@Valid @RequestBody DictBiz dict) {
		SysCacheEnums.DICT_BIZ.clear();
		return R.status(dictService.submit(dict));
	}


	/**
	 * 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		SysCacheEnums.DICT_BIZ.clear();
		final boolean flag = dictService.removeDict(ids);
		return R.status(flag);
	}

	/**
	 * 获取字典
	 */
	@GetMapping("/dictionary")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "获取字典", notes = "获取字典")
	public R<List<DictBiz>> dictionary(String code) {
		return R.data(DictBizCache.getList(code));
	}

	/**
	 * 获取字典树
	 */
	@GetMapping("/dictionary-tree")
	@ApiOperationSupport(order = 9)
	@ApiOperation(value = "获取字典树", notes = "获取字典树")
	public R<List<DictBizVO>> dictionaryTree(String code) {
		return R.data(DictBizWrapper.build().listNodeVO(DictBizCache.getList(code)));
	}


	/**
	 * 获取字典树
	 */
	@GetMapping("/dictionary-tree2")
	@ApiOperationSupport(order = 9)
	@ApiOperation(value = "获取字典树", notes = "获取字典树")
	public R<List<Dict2VO>> dictionaryTree2(String code) {
		final List<Dict> list = DictCache.of(code).getList();
		List<Dict2VO> tree = list.stream().map(dict -> BeanUtil.copy(dict, Dict2VO.class)).collect(Collectors.toList());
		return R.data(TreeUtil.toTree(tree));
	}
}

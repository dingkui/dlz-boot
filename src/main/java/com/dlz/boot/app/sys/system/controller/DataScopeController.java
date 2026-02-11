package com.dlz.boot.app.sys.system.controller;

import com.dlz.boot.app.comm.base.BaseController;
import com.dlz.boot.app.comm.base.Query;
import com.dlz.boot.app.sys.system.entity.DataScope;
import com.dlz.boot.app.sys.system.vo.DataScopeVO;
import com.dlz.boot.app.sys.system.wrapper.DataScopeWrapper;
import com.dlz.boot.comm.api.R;
import com.dlz.boot.comm.constant.Const;
import com.dlz.comm.cache.CacheHolder;
import com.dlz.db.modal.DB;
import com.dlz.db.modal.result.Page;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 数据权限控制器
 *
 * @author dk
 */
@RestController
@AllArgsConstructor
@RequestMapping(Const.AppName.SYSTEM_NAME + "/data-scope")
@Api(value = "数据权限", tags = "数据权限")
public class DataScopeController extends BaseController {


	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入dataScope")
	public R<DataScope> detail(DataScope dataScope) {
		DataScope detail = DB.Pojo.select(dataScope).queryBean();
		return R.data(detail);
	}

	/**
	 * 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入dataScope")
	public R<Page<DataScopeVO>> list(DataScope dataScope, Query query) {
		Page<DataScope> pages = mkQuery(dataScope,query).queryBeanPage();
		return R.data(DataScopeWrapper.build().pageVO(pages));
	}

	/**
	 * 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "新增", notes = "传入dataScope")
	public R save(@Valid @RequestBody DataScope dataScope) {
		CacheHolder.clearAll();
		return R.status(DB.Pojo.insertOrUpdate(dataScope)>0);
	}

	/**
	 * 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "修改", notes = "传入dataScope")
	public R update(@Valid @RequestBody DataScope dataScope) {
		CacheHolder.clearAll();
		return R.status(DB.Pojo.updateById(dataScope)>0);
	}

	/**
	 * 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "新增或修改", notes = "传入dataScope")
	public R submit(@Valid @RequestBody DataScope dataScope) {
		CacheHolder.clearAll();
		return R.status(DB.Pojo.insertOrUpdate(dataScope)>0);
	}


	/**
	 * 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "逻辑删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		CacheHolder.clearAll();
		return R.status(DB.Pojo.removeByIds(DataScope.class,ids)>0);
	}

}

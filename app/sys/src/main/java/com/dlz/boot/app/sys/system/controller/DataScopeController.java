package com.dlz.boot.app.sys.system.controller;

import com.dlz.boot.base.auth.annotation.PreAuth;
import com.dlz.boot.app.comm.constant.Const;
import com.dlz.boot.app.sys.system.entity.DataScope;
import com.dlz.boot.app.sys.system.vo.DataScopeVO;
import com.dlz.boot.app.sys.system.wrapper.DataScopeWrapper;
import com.dlz.boot.base.api.BaseDbController;
import com.dlz.boot.base.api.Query;
import com.dlz.boot.base.api.R;
import com.dlz.db.DB;
import com.dlz.db.model.Page;
import com.dlz.kit.cache.CacheHolder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 数据权限控制器
 *
 * @author dk
 */
@RestController
@AllArgsConstructor
@RequestMapping(Const.AppName.SYSTEM_NAME + "/data-scope")
@Api(value = "数据权限", tags = "数据权限")
@PreAuth("isSysAdmin()")
public class DataScopeController extends BaseDbController {

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperation(value = "详情", notes = "传入dataScope")
	public R<DataScope> detail(DataScope dataScope) {
		DataScope detail = DB.pojo.selectWrapper((Class<DataScope>) dataScope.getClass()).auto(dataScope).queryBean();
		return R.data(detail);
	}

	/**
	 * 分页
	 */
	@GetMapping("/list")
	@ApiOperation(value = "分页", notes = "传入dataScope")
	public R<Page<DataScopeVO>> list(DataScope dataScope, Query query) {
		Page<DataScope> pages = mkQuery(dataScope,query).queryBeanPage();
		return R.data(DataScopeWrapper.build().pageVO(pages));
	}

	/**
	 * 新增
	 */
	@PostMapping("/save")
	@ApiOperation(value = "新增", notes = "传入dataScope")
	public R save(@Valid @RequestBody DataScope dataScope) {
		CacheHolder.clearAll();
		return R.status(DB.pojo.save(dataScope)!=null);
	}

	/**
	 * 修改
	 */
	@PostMapping("/update")
	@ApiOperation(value = "修改", notes = "传入dataScope")
	public R update(@Valid @RequestBody DataScope dataScope) {
		CacheHolder.clearAll();
		return R.status(DB.pojo.updateById(dataScope)>0);
	}

	/**
	 * 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperation(value = "新增或修改", notes = "传入dataScope")
	public R submit(@Valid @RequestBody DataScope dataScope) {
		CacheHolder.clearAll();
		return R.status(DB.pojo.save(dataScope)!=null);
	}

	/**
	 * 删除
	 */
	@PostMapping("/remove")
	@ApiOperation(value = "逻辑删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		CacheHolder.clearAll();
		return R.status(DB.pojo.deleteByIds(DataScope.class,ids)>0);
	}

}

package com.dlz.boot.app.sys.system.controller;

import com.dlz.boot.app.comm.base.BaseController;
import com.dlz.boot.app.comm.base.Query;
import com.dlz.boot.app.sys.auth.aspect.PreAuth;
import com.dlz.boot.app.sys.auth.aspect.RoleConstant;
import com.dlz.boot.app.sys.system.cache.SysCacheEnums;
import com.dlz.boot.app.sys.system.entity.Param;
import com.dlz.boot.comm.api.R;
import com.dlz.boot.comm.constant.Const;
import com.dlz.db.modal.DB;
import com.dlz.db.modal.dto.Page;
import io.swagger.annotations.*;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.Map;

/**
 * 控制器
 *
 * @author dk
 */
@RestController
@AllArgsConstructor
@RequestMapping(Const.AppName.SYSTEM_NAME + "/param")
@Api(value = "参数管理", tags = "参数管理")
@PreAuth(RoleConstant.IS_SYS_ADMIN)
public class ParamController extends BaseController {
	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperation(value = "详情", notes = "传入param")
	public R<Param> detail(Param param) {
		return R.data(DB.Pojo.selectById(Param.class,param.getId()));
	}

	/**
	 * 分页
	 */
	@GetMapping("/list")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "paramName", value = "参数名称", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "paramKey", value = "参数键名", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "paramValue", value = "参数键值", paramType = "query", dataType = "string")
	})
	@ApiOperation(value = "分页", notes = "传入param")
	public R<Page<Param>> list(@ApiIgnore @RequestParam Map<String, Object> param, Query query) {
		return R.data(mkQuery(Param.class,query,param).queryBeanPage());
	}

	/**
	 * 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperation(value = "新增或修改", notes = "传入param")
	public R submit(@Valid @RequestBody Param param) {
		SysCacheEnums.PARAM.clear();
		return R.status(DB.Pojo.insertOrUpdate(param)>0);
	}


	/**
	 * 删除
	 */
	@PostMapping("/remove")
	@ApiOperation(value = "逻辑删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		SysCacheEnums.PARAM.clear();
		return R.status(DB.Pojo.deleteByIds(Param.class,ids)>0);
	}


}

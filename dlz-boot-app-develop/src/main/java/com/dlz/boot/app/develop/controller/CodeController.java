package com.dlz.boot.app.develop.controller;

import com.dlz.boot.app.develop.entity.Code;
import com.dlz.boot.app.develop.entity.Datasource;
import com.dlz.boot.app.develop.support.DlzCodeGenerator;
import com.dlz.boot.app.sys.auth.aspect.AuthFun;
import com.dlz.boot.app.sys.auth.aspect.PreAuth;
import com.dlz.boot.base.api.BaseController;
import com.dlz.boot.base.api.Query;
import com.dlz.boot.base.api.R;
import com.dlz.boot.base.util.function.Func;
import com.dlz.db.modal.DB;
import com.dlz.db.modal.dto.Page;
import io.swagger.annotations.*;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Parameter;

import jakarta.validation.Valid;
import java.util.Collection;
import java.util.Map;

/**
 * 控制器
 *
 * @author dk
 */
@Hidden
@RestController
@AllArgsConstructor
@RequestMapping("/ma-develop/code")
@Api(value = "代码生成", tags = "代码生成")
@PreAuth(AuthFun.IS_ADMINISTRATOR)
public class CodeController extends BaseController {

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperation(value = "详情", notes = "传入code")
	public R<Code> detail(Code code) {
		return R.data(DB.pojo.selectById(Code.class, code.getId()));
	}

	/**
	 * 分页
	 */
	@GetMapping("/list")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "codeName", value = "模块名", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "tableName", value = "表名", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "modelName", value = "实体名", paramType = "query", dataType = "string")
	})
	@ApiOperation(value = "分页", notes = "传入code")
	public R<Page<Code>> list(@Parameter(hidden = true) @RequestParam Map<String, Object> code, Query query) {
		return R.data(mkQuery(Code.class,query,code).queryBeanPage());
	}

	/**
	 * 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperation(value = "新增或修改", notes = "传入code")
	public R submit(@Valid @RequestBody Code code) {
		return R.status(DB.pojo.save(code)!=null);
	}


	/**
	 * 删除
	 */
	@PostMapping("/remove")
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(DB.pojo.deleteByIds(Code.class,ids)>0);
	}

	/**
	 * 复制
	 */
	@PostMapping("/copy")
	@ApiOperation(value = "复制", notes = "传入id")
	public R copy(@ApiParam(value = "主键", required = true) @RequestParam Long id) {
		Code code = DB.pojo.selectById(Code.class,id);
		code.setId(null);
		code.setCodeName(code.getCodeName() + "-copy");
		return R.status(DB.pojo.insert(code)!=null);
	}

	/**
	 * 代码生成
	 */
	@PostMapping("/gen-code")
	@ApiOperation(value = "代码生成", notes = "传入ids")
	public R genCode(@ApiParam(value = "主键集合", required = true) @RequestParam String ids, @RequestParam(defaultValue = "sword") String system) {
		Collection<Code> codes = DB.pojo.selectWrapper(Code.class).in(Code::getId,ids).list();
		codes.forEach(code -> {
			DlzCodeGenerator generator = new DlzCodeGenerator();
			// 设置数据源
			Datasource datasource = DB.pojo.selectById(Datasource.class,code.getDatasourceId());
			generator.setDriverName(datasource.getDriverClass());
			generator.setUrl(datasource.getUrl());
			generator.setUsername(datasource.getUsername());
			generator.setPassword(datasource.getPassword());
			// 设置基础配置
			generator.setCodeName(code.getCodeName());
			generator.setServiceName(code.getServiceName());
			generator.setPackageName(code.getPackageName());
			generator.setPackageDir(code.getApiPath());
			generator.setPackageWebDir(code.getWebPath());
			generator.setTablePrefix(Func.toStrArray(code.getTablePrefix()));
			generator.setIncludeTables(Func.toStrArray(code.getTableName()));
			// 设置是否继承基础业务字段
			generator.setHasSuperEntity(code.getBaseMode() == 2);
			// 设置是否开启包装器模式
			generator.setHasWrapper(code.getWrapMode() == 2);
			generator.run();
		});
		return R.success("代码生成成功");
	}


	/**
	 * 代码生成
	 */
	@PostMapping("/gen-code2")
	@ApiOperation(value = "代码生成", notes = "传入ids")
	public R genCode2(@ApiParam(value = "主键集合", required = true) @RequestParam String ids, @RequestParam(defaultValue = "sword") String system) {
		Collection<Code> codes = DB.pojo.selectWrapper(Code.class).in(Code::getId,ids).list();
		codes.forEach(code -> {
			DlzCodeGenerator generator = new DlzCodeGenerator();
			// 设置数据源
			Datasource datasource = DB.pojo.selectById(Datasource.class,code.getDatasourceId());
			generator.setDriverName(datasource.getDriverClass());
			generator.setUrl(datasource.getUrl());
			generator.setUsername(datasource.getUsername());
			generator.setPassword(datasource.getPassword());
			// 设置基础配置
			generator.setCodeName(code.getCodeName());
			generator.setServiceName(code.getServiceName());
			generator.setPackageName(code.getPackageName());
			generator.setPackageDir(code.getApiPath());
			generator.setPackageWebDir(code.getWebPath());
			generator.setTablePrefix(Func.toStrArray(code.getTablePrefix()));
			generator.setIncludeTables(Func.toStrArray(code.getTableName()));
			// 设置是否继承基础业务字段
			generator.setHasSuperEntity(code.getBaseMode() == 2);
			// 设置是否开启包装器模式
			generator.setHasWrapper(code.getWrapMode() == 2);
			generator.run();
		});
		return R.success("代码生成成功");
	}

}

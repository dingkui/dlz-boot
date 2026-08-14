package com.dlz.boot.app.sys.system.controller;


import com.dlz.boot.app.comm.constant.Const;
import com.dlz.boot.base.api.BaseController;
import com.dlz.boot.base.api.Query;
import com.dlz.boot.base.api.R;
import com.dlz.boot.base.log.model.LogApi;
import com.dlz.boot.base.log.model.LogError;
import com.dlz.db.modal.DB;
import com.dlz.db.modal.dto.Page;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Parameter;

import java.util.Map;

/**
 * 控制器
 *
 * @author dk
 */
@Hidden
@RestController
@AllArgsConstructor
@RequestMapping(Const.AppName.LOG_NAME)
public class LogApiController extends BaseController {
	/**
	 * 查询单条
	 */
	@GetMapping("/api/detail")
	public R<LogApi> apiDetail(LogApi log) {
		return R.data(DB.pojo.selectById(LogApi.class,log.getId()));
	}

	/**
	 * 查询多条(分页)
	 */
	@GetMapping("/api/list")
	public R<Page<LogApi>> apiList(@Parameter(hidden = true) @RequestParam Map<String, Object> log, Query query) {
		return R.data(mkQuery(LogApi.class,query,log).orderByDesc("create_time").page());
	}


	/**
	 * 查询单条
	 */
	@GetMapping("/error/detail")
	public R<LogError> errorDtail(LogError log) {
		return R.data(DB.pojo.selectById(LogError.class,log.getId()));
	}

	/**
	 * 查询多条(分页)
	 */
	@GetMapping("/error/list")
	public R<Page<LogError>> errorList(@Parameter(hidden = true) @RequestParam Map<String, Object> log, Query query) {
		return R.data(mkQuery(LogError.class,query,log).orderByDesc("create_time").page());
	}
}

package com.dlz.boot.app.sys.system.controller;


import com.dlz.boot.app.comm.base.BaseController;
import com.dlz.boot.app.comm.base.Query;
import com.dlz.boot.comm.api.R;
import com.dlz.boot.comm.constant.Const;
import com.dlz.boot.core.log.model.LogApi;
import com.dlz.boot.core.log.model.LogError;
import com.dlz.boot.core.log.model.LogUsual;
import com.dlz.framework.db.modal.DB;
import com.dlz.framework.db.modal.result.Page;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.util.Map;

/**
 * 控制器
 *
 * @author dk
 */
@ApiIgnore
@RestController
@AllArgsConstructor
@RequestMapping(Const.AppName.LOG_NAME)
public class LogApiController extends BaseController {


	/**
	 * 查询单条
	 */
	@GetMapping("/api/detail")
	public R<LogApi> apiDetail(LogApi log) {
		return R.data(DB.getById(LogApi.class,log.getId()));
	}

	/**
	 * 查询多条(分页)
	 */
	@GetMapping("/api/list")
	public R<Page<LogApi>> apiList(@ApiIgnore @RequestParam Map<String, Object> log, Query query) {
		return R.data(mkQuery(LogApi.class,query,log).orderByDesc("create_time").queryBeanPage());
	}


	/**
	 * 查询单条
	 */
	@GetMapping("/error/detail")
	public R<LogError> errorDtail(LogError log) {
		return R.data(DB.getById(LogError.class,log.getId()));
	}

	/**
	 * 查询多条(分页)
	 */
	@GetMapping("/error/list")
	public R<Page<LogError>> errorList(@ApiIgnore @RequestParam Map<String, Object> log, Query query) {
		return R.data(mkQuery(LogError.class,query,log).orderByDesc("create_time").queryBeanPage());
	}

	/**
	 * 查询单条
	 */
	@GetMapping("/usual/detail")
	public R<LogUsual> usualDetail(LogUsual log) {
		return R.data(DB.getById(LogUsual.class,log.getId()));
	}

	/**
	 * 查询多条(分页)
	 */
	@GetMapping("/usual/list")
	public R<Page<LogUsual>> usualList(@ApiIgnore @RequestParam Map<String, Object> log, Query query) {
		return R.data(mkQuery(LogUsual.class,query,log).orderByDesc("create_time").queryBeanPage());
	}

}

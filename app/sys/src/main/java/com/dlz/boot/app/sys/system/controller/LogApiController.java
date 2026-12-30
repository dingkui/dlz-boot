package com.dlz.boot.app.sys.system.controller;

import com.dlz.boot.app.comm.constant.Const;
import com.dlz.boot.base.api.BaseDbController;
import com.dlz.boot.base.api.Query;
import com.dlz.boot.base.api.R;
import com.dlz.boot.base.log.db.LogApiRow;
import com.dlz.boot.base.log.db.LogUsualRow;
import com.dlz.boot.base.log.db.LogErrorRow;
import com.dlz.db.DB;
import com.dlz.db.model.Page;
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
public class LogApiController extends BaseDbController {
    @GetMapping("/usual/detail")
    public R<LogUsualRow> usualDetail(@RequestParam Long id) {
        return R.data(DB.pojo.selectById(LogUsualRow.class, id));
    }

    @GetMapping("/usual/list")
    public R<Page<LogUsualRow>> usualList(@Parameter(hidden = true) @RequestParam Map<String, Object> params, Query query) {
        return R.data(mkQuery(LogUsualRow.class, query, params).orderByDesc("create_time", "id").queryBeanPage());
    }

	/**
	 * 查询单条
	 */
	@GetMapping("/api/detail")
	public R<LogApiRow> apiDetail(LogApiRow log) {
		return R.data(DB.pojo.selectById(LogApiRow.class,log.getId()));
	}

	/**
	 * 查询多条(分页)
	 */
	@GetMapping("/api/list")
	public R<Page<LogApiRow>> apiList(@Parameter(hidden = true) @RequestParam Map<String, Object> log, Query query) {
		return R.data(mkQuery(LogApiRow.class,query,log).orderByDesc("create_time").queryBeanPage());
	}

	/**
	 * 查询单条
	 */
	@GetMapping("/error/detail")
	public R<LogErrorRow> errorDtail(LogErrorRow log) {
		return R.data(DB.pojo.selectById(LogErrorRow.class,log.getId()));
	}

	/**
	 * 查询多条(分页)
	 */
	@GetMapping("/error/list")
	public R<Page<LogErrorRow>> errorList(@Parameter(hidden = true) @RequestParam Map<String, Object> log, Query query) {
		return R.data(mkQuery(LogErrorRow.class,query,log).orderByDesc("create_time").queryBeanPage());
	}
}

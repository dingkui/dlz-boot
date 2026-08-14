package com.dlz.boot.app.sys.desk.controller;

import com.dlz.boot.app.comm.constant.Const;
import com.dlz.boot.app.sys.desk.entity.Notice;
import com.dlz.boot.app.sys.desk.vo.NoticeVO;
import com.dlz.boot.app.sys.desk.wrapper.NoticeWrapper;
import com.dlz.boot.base.api.BaseController;
import com.dlz.boot.base.api.Query;
import com.dlz.boot.base.api.R;
import com.dlz.db.modal.DB;
import com.dlz.db.modal.dto.Page;
import io.swagger.annotations.*;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Parameter;

import java.util.Map;

/**
 * 控制器
 *
 * @author dk
 */
@RestController
@RequestMapping(Const.AppName.DESK_NAME + "/notice")
@AllArgsConstructor
@Api(value = "用户博客", tags = "博客接口")
public class NoticeController extends BaseController {


	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperation(value = "详情", notes = "传入notice")
	public R<NoticeVO> detail(Notice notice) {
		return R.data(NoticeWrapper.build().entityVO(DB.pojo.selectById(Notice.class,notice.getId())));
	}

	/**
	 * 分页
	 */
	@GetMapping("/list")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "category", value = "公告类型", paramType = "query", dataType = "integer"),
		@ApiImplicitParam(name = "title", value = "公告标题", paramType = "query", dataType = "string")
	})
	@ApiOperation(value = "分页", notes = "传入notice")
	public R<Page<NoticeVO>> list(@Parameter(hidden = true) @RequestParam Map<String, Object> notice, Query query) {
		NoticeWrapper.build().noticeQuery(notice);
		Page<Notice> pages = mkQuery(Notice.class,query,notice).page();
		return R.data(NoticeWrapper.build().pageVO(pages));
	}

	/**
	 * 多表联合查询自定义分页
	 */
	@GetMapping("/page")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "category", value = "公告类型", paramType = "query", dataType = "integer"),
		@ApiImplicitParam(name = "title", value = "公告标题", paramType = "query", dataType = "string")
	})
	@ApiOperation(value = "分页", notes = "传入notice")
	public R<Page<NoticeVO>> page(@Parameter(hidden = true) Notice notice, Query query) {
		return R.data(mkQuery(notice,query).page(NoticeVO.class));
	}

	/**
	 * 新增
	 */
	@PostMapping("/save")
	@ApiOperation(value = "新增", notes = "传入notice")
	public R save(@RequestBody Notice notice) {
		return R.status(DB.pojo.save(notice)!=null);
	}

	/**
	 * 修改
	 */
	@PostMapping("/update")
	@ApiOperation(value = "修改", notes = "传入notice")
	public R update(@RequestBody Notice notice) {
		return R.status(DB.pojo.updateById(notice)!=null);
	}

	/**
	 * 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperation(value = "新增或修改", notes = "传入notice")
	public R submit(@RequestBody Notice notice) {
		return R.status(DB.pojo.save(notice)!=null);
	}

	/**
	 * 删除
	 */
	@PostMapping("/remove")
	@ApiOperation(value = "逻辑删除", notes = "传入notice")
	public R remove(@ApiParam(value = "主键集合") @RequestParam String ids) {
		return R.status(DB.pojo.deleteByIds(Notice.class,ids)>0);
	}

}

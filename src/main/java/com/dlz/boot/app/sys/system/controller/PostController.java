package com.dlz.boot.app.sys.system.controller;

import com.dlz.boot.app.comm.base.BaseController;
import com.dlz.boot.app.comm.base.Query;
import com.dlz.boot.app.sys.system.entity.Param;
import com.dlz.boot.app.sys.system.entity.Post;
import com.dlz.boot.app.sys.system.vo.PostVO;
import com.dlz.boot.app.sys.system.wrapper.PostWrapper;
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
import java.util.List;

/**
 * 岗位表 控制器
 *
 * @author dk
 */
@RestController
@AllArgsConstructor
@RequestMapping(Const.AppName.SYSTEM_NAME + "/post")
@Api(value = "岗位", tags = "岗位")
public class PostController extends BaseController {


	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入post")
	public R<PostVO> detail(Post post) {
		return R.data(PostWrapper.build().entityVO(DB.Pojo.getById(Post.class,post.getId())));
	}

	/**
	 * 分页 岗位表
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入post")
	public R<Page<PostVO>> list(Post post, Query query) {
		return R.data(PostWrapper.build().pageVO(mkQuery(post, query).queryBeanPage()));
	}


	/**
	 * 自定义分页 岗位表
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入post")
	public R<Page<Post>> page(PostVO post, Query query) {
		return R.data(mkQuery(Post.class, query,null).queryBeanPage());
	}

	/**
	 * 新增 岗位表
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入post")
	public R save(@Valid @RequestBody Post post) {
		CacheHolder.clearAll();
		return R.status(DB.Pojo.insert(post).execute()>0);
	}

	/**
	 * 修改 岗位表
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入post")
	public R update(@Valid @RequestBody Post post) {
		CacheHolder.clearAll();
		return R.status(DB.Pojo.updateById(post)>0);
	}

	/**
	 * 新增或修改 岗位表
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入post")
	public R submit(@Valid @RequestBody Post post) {
		CacheHolder.clearAll();
		return R.status(DB.Pojo.insertOrUpdate(post)>0);
	}


	/**
	 * 删除 岗位表
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "逻辑删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		CacheHolder.clearAll();
		return R.status(DB.Pojo.removeByIds(Param.class,ids)>0);
	}

	/**
	 * 下拉数据源
	 */
	@GetMapping("/select")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "下拉数据源", notes = "传入post")
	public R<List<Post>> select() {
		List<Post> list = DB.Pojo.select(Post.class).setAllowFullQuery(true).queryBeanList();
		return R.data(list);
	}

}

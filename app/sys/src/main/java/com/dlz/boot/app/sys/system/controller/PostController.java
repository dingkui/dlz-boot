package com.dlz.boot.app.sys.system.controller;

import com.dlz.boot.base.auth.annotation.PreAuth;
import com.dlz.boot.app.comm.constant.Const;
import com.dlz.boot.app.sys.system.entity.Param;
import com.dlz.boot.app.sys.system.entity.Post;
import com.dlz.boot.app.sys.system.vo.PostVO;
import com.dlz.boot.app.sys.system.wrapper.PostWrapper;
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
public class PostController extends BaseDbController {

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperation(value = "详情", notes = "传入post")
	public R<PostVO> detail(Post post) {
		return R.data(PostWrapper.build().entityVO(DB.pojo.selectById(Post.class,post.getId())));
	}

	/**
	 * 分页 岗位表
	 */
	@GetMapping("/list")
	@ApiOperation(value = "分页", notes = "传入post")
	public R<Page<PostVO>> list(Post post, Query query) {
		return R.data(PostWrapper.build().pageVO(mkQuery(post, query).queryBeanPage()));
	}

	/**
	 * 自定义分页 岗位表
	 */
	@GetMapping("/page")
	@ApiOperation(value = "分页", notes = "传入post")
	public R<Page<Post>> page(PostVO post, Query query) {
		return R.data(mkQuery(Post.class, query,null).queryBeanPage());
	}

	/**
	 * 新增 岗位表
	 */
	@PostMapping("/save")
	@ApiOperation(value = "新增", notes = "传入post")
	@PreAuth("isSysAdmin()")
	public R save(@Valid @RequestBody Post post) {
		CacheHolder.clearAll();
		return R.status(DB.pojo.insert(post)!=null);
	}

	/**
	 * 修改 岗位表
	 */
	@PostMapping("/update")
	@ApiOperation(value = "修改", notes = "传入post")
	@PreAuth("isSysAdmin()")
	public R update(@Valid @RequestBody Post post) {
		CacheHolder.clearAll();
		return R.status(DB.pojo.updateById(post) > 0);
	}

	/**
	 * 新增或修改 岗位表
	 */
	@PostMapping("/submit")
	@ApiOperation(value = "新增或修改", notes = "传入post")
	@PreAuth("isSysAdmin()")
	public R submit(@Valid @RequestBody Post post) {
		CacheHolder.clearAll();
		return R.status(DB.pojo.save(post)!=null);
	}

	/**
	 * 删除 岗位表
	 */
	@PostMapping("/remove")
	@ApiOperation(value = "逻辑删除", notes = "传入ids")
	@PreAuth("isSysAdmin()")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		CacheHolder.clearAll();
		return R.status(DB.pojo.deleteByIds(Param.class,ids)>0);
	}

	/**
	 * 下拉数据源
	 */
	@GetMapping("/select")
	@ApiOperation(value = "下拉数据源", notes = "传入post")
	public R<List<Post>> select() {
		List<Post> list = DB.pojo.selectWrapper(Post.class).setAllowFullQuery(true).queryBeanList();
		return R.data(list);
	}

}

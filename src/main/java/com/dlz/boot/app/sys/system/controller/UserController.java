package com.dlz.boot.app.sys.system.controller;


import com.dlz.boot.app.comm.base.BaseController;
import com.dlz.boot.app.comm.base.Query;
import com.dlz.boot.app.sys.auth.aspect.PreAuth;
import com.dlz.boot.app.sys.auth.aspect.RoleConstant;
import com.dlz.boot.app.sys.auth.constant.CacheNames;
import com.dlz.boot.app.sys.system.cache.SysCacheEnums;
import com.dlz.boot.app.sys.system.entity.User;
import com.dlz.boot.app.sys.system.excel.UserExcel;
import com.dlz.boot.app.sys.system.excel.UserImporter;
import com.dlz.boot.app.sys.system.service.IUserService;
import com.dlz.boot.app.sys.system.vo.UserVO;
import com.dlz.boot.app.sys.system.wrapper.UserWrapper;
import com.dlz.boot.comm.api.R;
import com.dlz.boot.comm.constant.Const;
import com.dlz.boot.comm.utils.Func;
import com.dlz.boot.core.excel.util.ExcelUtil;
import com.dlz.boot.core.secure.TokenUser;
import com.dlz.comm.cache.CacheUtil;
import com.dlz.comm.json.JSONMap;
import com.dlz.comm.util.DateUtil;
import com.dlz.framework.db.modal.DB;
import com.dlz.framework.db.modal.para.WrapperQuery;
import com.dlz.framework.db.modal.result.Page;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 控制器
 *
 * @author dk
 */
@ApiIgnore
@RestController
@RequestMapping(Const.AppName.USER_NAME)
@AllArgsConstructor
public class UserController extends BaseController {

	private final IUserService userService;

	/**
	 * 查询单条
	 */
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "查看详情", notes = "传入id")
	@GetMapping("/detail")
	@PreAuth(RoleConstant.IS_SYS_ADMIN)
	public R<UserVO> detail(User user) {
		User detail = DB.query(User.class).eq("id", user.getId()).queryBean();
		return R.data(UserWrapper.build().entityVO(detail));
	}

	/**
	 * 查询单条
	 */
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "查看详情", notes = "传入id")
	@GetMapping("/info")
	public R<UserVO> info(TokenUser user) {
		User detail = DB.query(User.class).eq("id", user.getUserId()).queryBean();
		return R.data(UserWrapper.build().entityVO(detail));
	}

	/**
	 * 用户列表
	 */
	@GetMapping("/list")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "account", value = "账号名", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "realName", value = "姓名", paramType = "query", dataType = "string")
	})
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "列表", notes = "传入account和realName")
	@PreAuth(RoleConstant.IS_SYS_ADMIN)
	public R<Page<UserVO>> list(@ApiIgnore @RequestParam Map<String, Object> user, Query query) {
		Page<User> pages = queryPage(User.class,query,user);
		return R.data(UserWrapper.build().toVo(pages));
	}

	/**
	 * 自定义用户列表
	 */
	@GetMapping("/page")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "account", value = "账号名", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "realName", value = "姓名", paramType = "query", dataType = "string")
	})
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "列表", notes = "传入account和realName")
	@PreAuth(RoleConstant.IS_SYS_ADMIN)
	public R<Page<UserVO>> page(@ApiIgnore User user, Query query, Long deptId) {
		user.setDeptId(null);
		final WrapperQuery<User> userWrapperQuery = mkQuery(user, query)
				.setAllowFullQuery(true);
		userWrapperQuery.getPm().setAllowFullQuery(true);
		if(deptId!=null){
//			List<Long> deptIdList = SysCache.getDeptChildIds(deptId);
//			if(deptIdList!=null && deptIdList.size()>0){
//				final String ids = deptIdList.stream().map(item -> item + "").collect(Collectors.joining(","));
//				String sql = "id in (SELECT user_id FROM sys_user_dept sd,sys_dept d WHERE sd.dept_id=d.id and ancestors like #{dept})";
//				userWrapperQuery.sql(sql, new JSONMap("dept",deptId+"%"));
//			}
			String sql = "id in (SELECT user_id FROM sys_user_dept sd,sys_dept d WHERE sd.dept_id=d.id and (d.id=#{deptId} or d.ancestors like concat(concat('%,',#{deptId}),'%')))";
			userWrapperQuery.sql(sql, new JSONMap("deptId",deptId));
		}
		return R.data(UserWrapper.build().pageVO(userWrapperQuery.queryBeanPage()));
	}

	/**
	 * 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增或修改", notes = "传入User")
	@PreAuth(RoleConstant.IS_SYS_ADMIN)
	public R submit(@Valid @RequestBody User user) {
		SysCacheEnums.USER.clear();
		return R.status(userService.submit(user));
	}

	/**
	 * 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入User")
	public R update(@Valid @RequestBody User user) {
		SysCacheEnums.USER.clear();
		return R.status(userService.updateUser(user));
	}

	/**
	 * 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "删除", notes = "传入id集合")
	@PreAuth(RoleConstant.IS_SYS_ADMIN)
	public R remove(@RequestParam String ids) {
		SysCacheEnums.USER.clear();
		return R.status(userService.removeUser(ids));
	}

	/**
	 * 设置菜单权限
	 */
	@PostMapping("/grant")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "权限设置", notes = "传入roleId集合以及menuId集合")
	@PreAuth(RoleConstant.IS_SYS_ADMIN)
	public R grant(@ApiParam(value = "userId集合", required = true) @RequestParam String userIds,
				   @ApiParam(value = "roleId集合", required = true) @RequestParam String roleIds) {
		boolean temp = userService.grant(userIds, roleIds);
		SysCacheEnums.USER.clear();
		return R.status(temp);
	}

	/**
	 * 重置密码
	 */
	@PostMapping("/reset-password")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "初始化密码", notes = "传入userId集合")
	@PreAuth(RoleConstant.IS_SYS_ADMIN)
	public R<String> resetPassword(@ApiParam(value = "userId集合", required = true) @RequestParam String userIds) {
		String temp = userService.resetPassword(userIds);
		SysCacheEnums.USER.clear();
		return R.data(temp);
	}

	/**
	 * 修改密码
	 */
	@PostMapping("/update-password")
	@ApiOperationSupport(order = 9)
	@ApiOperation(value = "修改密码", notes = "传入密码")
	public R updatePassword(TokenUser user, @ApiParam(value = "旧密码", required = true) @RequestParam String oldPassword,
                            @ApiParam(value = "新密码", required = true) @RequestParam String newPassword,
                            @ApiParam(value = "新密码", required = true) @RequestParam String newPassword1) {
		boolean temp = userService.updatePassword(user.getUserId(), oldPassword, newPassword, newPassword1);
		SysCacheEnums.USER.clear();
		return R.status(temp);
	}

	/**
	 * 修改基本信息
	 */
	@PostMapping("/update-info")
	@ApiOperationSupport(order = 10)
	@ApiOperation(value = "修改基本信息", notes = "传入User")
	public R updateInfo(@Valid @RequestBody JSONMap user) {
		SysCacheEnums.USER.clear();
		final User as = user.as(User.class);
		as.setPassword(user.getStr("passwd"));
		return R.status(userService.updateUserInfo(as));
	}

	/**
	 * 用户列表
	 */
	@GetMapping("/user-list")
	@ApiOperationSupport(order = 11)
	@ApiOperation(value = "用户列表", notes = "传入user")
	public R<List<User>> userList(User user) {
		List<User> list = DB.query(user).queryBeanList();
		return R.data(list);
	}

	/**
	 * 导入用户
	 */
	@PostMapping("import-user")
	@ApiOperationSupport(order = 12)
	@ApiOperation(value = "导入用户", notes = "传入excel")
	public R importUser(MultipartFile file, Integer isCovered) {
		UserImporter userImporter = new UserImporter(userService, isCovered == 1);
		ExcelUtil.save(file, userImporter, UserExcel.class);
		SysCacheEnums.USER.clear();
		return R.success("操作成功");
	}

	/**
	 * 导出用户
	 */
	@GetMapping("export-user")
	@ApiOperationSupport(order = 13)
	@ApiOperation(value = "导出用户", notes = "传入user")
	public void exportUser(@ApiIgnore @RequestParam Map<String, Object> user, TokenUser TokenUser, HttpServletResponse response) {
		final WrapperQuery<User> eq = DB.query(User.class).auto(user).eq(User::getIsDeleted, Const.DlzConstant.DB_NOT_DELETED);
		List<UserExcel> list = eq.queryList(UserExcel.class);
		ExcelUtil.export(response, "用户数据" + DateUtil.DATE_MINI.formatNow(), "用户数据表", list, UserExcel.class);
	}

	/**
	 * 导出模板
	 */
	@GetMapping("export-template")
	@ApiOperationSupport(order = 14)
	@ApiOperation(value = "导出模板")
	public void exportUser(HttpServletResponse response) {
		List<UserExcel> list = new ArrayList<>();
		ExcelUtil.export(response, "用户数据模板", "用户数据表", list, UserExcel.class);
	}


	/**
	 * 第三方注册用户
	 */
	@PostMapping("/register-guest")
	@ApiOperationSupport(order = 15)
	@ApiOperation(value = "第三方注册用户", notes = "传入user")
	public R registerGuest(User user, Long oauthId) {
		return R.status(userService.registerGuest(user, oauthId));
	}

	/**
	 * 配置用户平台信息
	 */
	@PostMapping("/update-platform")
	@ApiOperationSupport(order = 16)
	@ApiOperation(value = "配置用户平台信息", notes = "传入user")
	public R updatePlatform(Long userId, Integer userType, String userExt) {
		return R.status(userService.updatePlatform(userId, userType, userExt));
	}

	/**
	 * 查看平台详情
	 */
	@ApiOperationSupport(order = 17)
	@ApiOperation(value = "查看平台详情", notes = "传入id")
	@GetMapping("/platform-detail")
	@PreAuth(RoleConstant.IS_SYS_ADMIN)
	public R<UserVO> platformDetail(User user) {
		return R.data(userService.platformDetail(user));
	}


	/**
	 * 用户列表查询
	 */
	@ApiImplicitParams({
		@ApiImplicitParam(name = "name", value = "人员姓名", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "deptName", value = "部门名称", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "postName", value = "职位名称", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "current", value = "当前页数", paramType = "query", dataType = "int"),
		@ApiImplicitParam(name = "size", value = "每页数量", paramType = "query", dataType = "int")
	})
	@ApiOperationSupport(order = 18)
	@ApiOperation(value = "用户列表查询", notes = "用户列表查询")
	@GetMapping("/search/user")
	public R<Page<UserVO>> userSearch(@ApiIgnore UserVO user, @ApiIgnore Query query) {
		return R.data(userService.selectUserSearch(user, query));
	}

	/**
	 * 用户解锁
	 */
	@PostMapping("/unlock")
	@ApiOperationSupport(order = 19)
	@ApiOperation(value = "账号解锁", notes = "传入id")
	@PreAuth(RoleConstant.IS_SYS_ADMIN)
	public R unlock(String userIds) {
		List<User> userList = DB.query(User.class).in(User::getId, Func.toLongList(userIds)).queryBeanList();
		userList.forEach(user -> CacheUtil.evict(CacheNames.USER_FAIL_KEY, user.getAccount()));
		SysCacheEnums.USER.clear();
		return R.success("操作成功");
	}

}

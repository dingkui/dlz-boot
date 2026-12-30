package com.dlz.boot.app.sys.system.controller;

import com.dlz.boot.app.comm.constant.Const;
import com.dlz.boot.app.sys.auth.aspect.AuthFun;
import com.dlz.boot.base.auth.annotation.PreAuth;
import com.dlz.boot.app.sys.auth.constant.CacheNames;
import com.dlz.boot.app.sys.system.cache.SysCacheEnums;
import com.dlz.boot.app.sys.system.entity.User;
import com.dlz.boot.app.sys.system.excel.UserExcel;
import com.dlz.boot.app.sys.system.excel.UserImporter;
import com.dlz.boot.app.sys.system.service.IUserService;
import com.dlz.boot.app.sys.system.vo.UserVO;
import com.dlz.boot.app.sys.system.wrapper.UserWrapper;
import com.dlz.boot.base.api.BaseDbController;
import com.dlz.boot.base.api.Query;
import com.dlz.boot.base.api.R;
import com.dlz.boot.base.auth.model.TokenUser;
import com.dlz.boot.base.auth.util.AuthUtil;
import com.dlz.boot.base.excel.util.ExcelUtil;
import com.dlz.db.DB;
import com.dlz.db.model.Page;
import com.dlz.db.wrapper.PojoQuery;
import com.dlz.kit.cache.CacheUtil;
import com.dlz.kit.json.JSONMap;
import com.dlz.kit.util.DateUtil;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Parameter;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 控制器
 *
 * @author dk
 */
@Hidden
@RestController
@RequestMapping(Const.AppName.USER_NAME)
@AllArgsConstructor
public class UserController extends BaseDbController {

	private final IUserService userService;

	/**
	 * 查询单条
	 */
	@ApiOperation(value = "查看详情", notes = "传入id")
	@GetMapping("/detail")
	@PreAuth(AuthFun.IS_SYS_ADMIN)
	public R<UserVO> detail(User user) {
		User detail = DB.pojo.selectById(User.class, user.getId());
		return R.data(UserWrapper.build().entityVO(detail));
	}

	/**
	 * 查询单条
	 */
	@ApiOperation(value = "查看详情", notes = "传入id")
	@GetMapping("/info")
	public R<UserVO> info() {
        TokenUser user= AuthUtil.getUser();
		User detail = DB.pojo.selectById(User.class, user.getUserId());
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
	@ApiOperation(value = "列表", notes = "传入account和realName")
	@PreAuth(AuthFun.IS_SYS_ADMIN)
	public R<Page<UserVO>> list(@Parameter(hidden = true) @RequestParam Map<String, Object> user, Query query) {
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
	@ApiOperation(value = "列表", notes = "传入account和realName")
	@PreAuth(AuthFun.IS_SYS_ADMIN)
	public R<Page<UserVO>> page(@Parameter(hidden = true) User user, Query query, Long deptId) {
		user.setDeptId(null);
		final PojoQuery<User> userPojoQuery = mkQuery(user, query)
				.setAllowFullQuery(true);
		userPojoQuery.getPm().setAllowFullQuery(true);
		if(deptId!=null){
//			List<Long> deptIdList = SysCache.getDeptChildIds(deptId);
//			if(deptIdList!=null && deptIdList.size()>0){
//				final String ids = deptIdList.stream().map(item -> item + "").collect(Collectors.joining(","));
//				String sql = "id in (SELECT user_id FROM sys_user_dept sd,sys_dept d WHERE sd.dept_id=d.id and ancestors like #{dept})";
//				userPojoQuery.sql(sql, new JSONMap("dept",deptId+"%"));
//			}
			String sql = "id in (SELECT user_id FROM sys_user_dept sd,sys_dept d WHERE sd.dept_id=d.id and (d.id=#{deptId} or d.ancestors like concat(concat('%,',#{deptId}),'%')))";
			userPojoQuery.sql(sql, new JSONMap("deptId",deptId));
		}
		return R.data(UserWrapper.build().pageVO(userPojoQuery.queryBeanPage()));
	}

	/**
	 * 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperation(value = "新增或修改", notes = "传入User")
	@PreAuth(AuthFun.IS_SYS_ADMIN)
	public R submit(@Valid @RequestBody User user) {
		return R.status(userService.submit(user));
	}

	/**
	 * 修改
	 */
	@PostMapping("/update")
	@ApiOperation(value = "修改", notes = "传入User")
	@PreAuth("isSysAdmin()")
	public R update(@Valid @RequestBody User user) {
		return R.status(userService.updateUser(user));
	}

	/**
	 * 删除
	 */
	@PostMapping("/remove")
	@ApiOperation(value = "删除", notes = "传入id集合")
	@PreAuth(AuthFun.IS_SYS_ADMIN)
	public R remove(@RequestParam String ids) {
		return R.status(userService.removeUser(ids));
	}

	/**
	 * 设置菜单权限
	 */
	@PostMapping("/grant")
	@ApiOperation(value = "权限设置", notes = "传入roleId集合以及menuId集合")
	@PreAuth(AuthFun.IS_SYS_ADMIN)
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
	@ApiOperation(value = "初始化密码", notes = "传入userId集合")
	@PreAuth(AuthFun.IS_SYS_ADMIN)
	public R<String> resetPassword(@ApiParam(value = "userId集合", required = true) @RequestParam String userIds) {
		String temp = userService.resetPassword(userIds);
		SysCacheEnums.USER.clear();
		return R.data(temp);
	}

	/**
	 * 修改密码
	 */
	@PostMapping("/update-password")
	@ApiOperation(value = "修改密码", notes = "传入密码")
	public R updatePassword(@ApiParam(value = "旧密码", required = true) @RequestParam String oldPassword,
                            @ApiParam(value = "新密码", required = true) @RequestParam String newPassword,
                            @ApiParam(value = "新密码", required = true) @RequestParam String newPassword1) {
        TokenUser user=AuthUtil.getUser();
		boolean temp = userService.updatePassword(user.getUserId(), oldPassword, newPassword, newPassword1);
		SysCacheEnums.USER.clear();
		return R.status(temp);
	}

	/**
	 * 修改基本信息
	 */
	@PostMapping("/update-info")
	@ApiOperation(value = "修改基本信息", notes = "传入User")
	public R updateInfo(@Valid @RequestBody JSONMap user) {
		User as = new User();
        as.setId(AuthUtil.getUserId());
        as.setAvatar(user.getStr("avatar"));
        as.setName(user.getStr("name"));
        as.setPhone(user.getStr("phone"));
        as.setRealName(user.getStr("realName"));
        as.setEmail(user.getStr("email"));
        return R.status(userService.updateUserInfo(as));
	}

	/**
	 * 用户列表
	 */
	@GetMapping("/user-list")
	@ApiOperation(value = "用户列表", notes = "传入user")
	@PreAuth("isSysAdmin()")
	public R<List<User>> userList(User user) {
		List<User> list = DB.pojo.selectWrapper(User.class).auto(user).queryBeanList();
		return R.data(list);
	}

	/**
	 * 导入用户
	 */
	@PostMapping("import-user")
	@ApiOperation(value = "导入用户", notes = "传入excel")
	@PreAuth("isSysAdmin()")
	public R importUser(MultipartFile file, Integer isCovered) {
		UserImporter userImporter = new UserImporter(userService, Integer.valueOf(1).equals(isCovered));
		ExcelUtil.save(file, userImporter, UserExcel.class);
		SysCacheEnums.USER.clear();
		return R.success("操作成功");
	}

	/**
	 * 导出用户
	 */
	@GetMapping("export-user")
	@ApiOperation(value = "导出用户", notes = "传入user")
	@PreAuth("isSysAdmin()")
	public void exportUser(@Parameter(hidden = true) @RequestParam Map<String, Object> user, HttpServletResponse response) {
		final PojoQuery<User> eq = DB.pojo.selectWrapper(User.class).auto(user).eq(User::getDeleted, Const.DlzConstant.DB_NOT_DELETED);
		List<UserExcel> list = eq.queryList(UserExcel.class);
		ExcelUtil.export(response, "用户数据" + DateUtil.DATE_MINI.formatNow(), "用户数据表", list, UserExcel.class);
	}

	/**
	 * 导出模板
	 */
	@GetMapping("export-template")
	@ApiOperation(value = "导出模板")
	@PreAuth("isSysAdmin()")
	public void exportUser(HttpServletResponse response) {
		List<UserExcel> list = new ArrayList<>();
		ExcelUtil.export(response, "用户数据模板", "用户数据表", list, UserExcel.class);
	}

	/**
	 * 第三方注册用户
	 */
	@PostMapping("/register-guest")
	@ApiOperation(value = "第三方注册用户", notes = "传入user")
	public R registerGuest(User user, Long oauthId) {
		return R.status(userService.registerGuest(user, oauthId));
	}

	/**
	 * 配置用户平台信息
	 */
	@PostMapping("/update-platform")
	@ApiOperation(value = "配置用户平台信息", notes = "传入user")
	@PreAuth("isSysAdmin()")
	public R updatePlatform(Long userId, Integer userType, String userExt) {
		return R.status(userService.updatePlatform(userId, userType, userExt));
	}

	/**
	 * 查看平台详情
	 */
	@ApiOperation(value = "查看平台详情", notes = "传入id")
	@GetMapping("/platform-detail")
	@PreAuth(AuthFun.IS_SYS_ADMIN)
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
	@ApiOperation(value = "用户列表查询", notes = "用户列表查询")
	@GetMapping("/search/user")
	@PreAuth("isSysAdmin()")
	public R<Page<UserVO>> userSearch(@Parameter(hidden = true) UserVO user, @Parameter(hidden = true) Query query) {
		return R.data(userService.selectUserSearch(user, query));
	}

	/**
	 * 用户解锁
	 */
	@PostMapping("/unlock")
	@ApiOperation(value = "账号解锁", notes = "传入id")
	@PreAuth(AuthFun.IS_SYS_ADMIN)
	public R unlock(String userIds) {
		List<User> userList = DB.pojo.selectByIds(User.class, userIds);
		userList.forEach(user -> CacheUtil.evict(CacheNames.USER_FAIL_KEY, user.getAccount()));
		SysCacheEnums.USER.clear();
		return R.success("操作成功");
	}

}

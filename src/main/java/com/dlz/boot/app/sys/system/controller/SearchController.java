package com.dlz.boot.app.sys.system.controller;

import com.dlz.boot.app.comm.base.BaseController;
import com.dlz.boot.app.comm.base.Query;
import com.dlz.boot.app.sys.system.entity.Post;
import com.dlz.boot.app.sys.system.service.IDeptService;
import com.dlz.boot.app.sys.system.service.IRoleService;
import com.dlz.boot.app.sys.system.vo.DeptVO;
import com.dlz.boot.app.sys.system.vo.PostVO;
import com.dlz.boot.app.sys.system.vo.RoleVO;
import com.dlz.boot.app.sys.system.wrapper.PostWrapper;
import com.dlz.boot.comm.api.R;
import com.dlz.boot.comm.constant.Const;
import com.dlz.comm.util.StringUtils;
import com.dlz.framework.db.modal.para.WrapperQuery;
import com.dlz.framework.db.modal.result.Page;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 查询控制器
 *
 * @author dk
 */
@RestController
@AllArgsConstructor
@RequestMapping(Const.AppName.SYSTEM_NAME + "/search")
@Api(value = "查询", tags = "查询")
public class SearchController extends BaseController {

    private final IRoleService roleService;

    private final IDeptService deptService;


    /**
     * 角色信息查询
     */
    @GetMapping("/role")
    @ApiOperationSupport(order = 1)
    @ApiOperation(value = "角色信息查询", notes = "传入roleName或者parentId")
    public R<List<RoleVO>> roleSearch(String roleName, Long parentId) {
        return R.data(roleService.search(roleName, parentId));
    }

    /**
     * 部门信息查询
     */
    @GetMapping("/dept")
    @ApiOperationSupport(order = 2)
    @ApiOperation(value = "部门信息查询", notes = "传入deptName或者parentId")
    public R<List<DeptVO>> deptSearch(String deptName, Long parentId) {
        return R.data(deptService.search(deptName, parentId));
    }

    /**
     * 岗位信息查询
     */
    @GetMapping("/post")
    @ApiOperationSupport(order = 3)
    @ApiOperation(value = "岗位信息查询", notes = "传入postName")
    public R<Page<PostVO>> postSearch(String postName, Query query) {
        final WrapperQuery<Post> postWrapperQuery = mkQuery(Post.class, query, null);
        if (!StringUtils.isBlank(postName)) {
            postWrapperQuery.lk(Post::getPostName, postName);
        }
        return R.data(PostWrapper.build().pageVO(postWrapperQuery.queryBeanPage()));
    }

}

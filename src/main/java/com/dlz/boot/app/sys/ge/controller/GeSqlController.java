package com.dlz.boot.app.sys.ge.controller;

import com.dlz.boot.app.sys.auth.aspect.PreAuth;
import com.dlz.boot.app.sys.auth.aspect.RoleConstant;
import com.dlz.boot.app.sys.system.cache.SysCacheEnums;
import com.dlz.boot.comm.api.R;
import com.dlz.comm.json.JSONMap;
import com.dlz.framework.db.holder.SqlHolder;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * sql配置表 控制器
 *
 * @since 2023-12-11
 */
@RestController
@AllArgsConstructor
@RequestMapping("/ge/")
@Api(value = "sql配置表", tags = "sql配置表接口")
public class GeSqlController extends BaseGeController {
    private final String name = "geSql";
    private final String appName = "sys";

    @PostMapping(appName+"/submit_"+name)
    @ApiOperationSupport(order = 1)
    @PreAuth(RoleConstant.IS_ADMINISTRATOR)
    public R submit(@ApiParam(value = "模块内容", required = true) @RequestBody JSONMap body) {
        int submit = doSubmit(appName, name, body);
        if (submit>0) {
            String sqlKey = "key." + body.getStr("sqlKey");
            SqlHolder.addSqlSetting(sqlKey, body.getStr("sqlValue"),true);
            SysCacheEnums.SQL.evict(sqlKey);
        }
        return submit > 0 ? R.success(submit==1?"新增成功":"更新成功") : R.fail("操作失败");
    }

    @PostMapping(appName+"/remove_"+name)
    @ApiOperationSupport(order = 2)
    @PreAuth(RoleConstant.IS_ADMINISTRATOR)
    public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
        int remove = doDelete(appName, name, ids);
        if (remove>0) {
            SqlHolder.reLoad();
            SysCacheEnums.SQL.clear();
        }
        return remove > 0 ? R.success("删除成功") : R.fail("操作失败");
    }
}

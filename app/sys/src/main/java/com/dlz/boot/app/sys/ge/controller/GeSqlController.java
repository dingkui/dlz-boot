package com.dlz.boot.app.sys.ge.controller;

import com.dlz.boot.app.sys.auth.aspect.AuthFun;
import com.dlz.boot.base.auth.annotation.PreAuth;
import com.dlz.boot.app.sys.system.cache.SysCacheEnums;
import com.dlz.boot.base.api.R;
import com.dlz.db.internal.holder.SqlHolder;
import com.dlz.kit.json.JSONMap;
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
    @PreAuth(AuthFun.IS_ADMINISTRATOR)
    public R submit(@ApiParam(value = "模块内容", required = true) @RequestBody JSONMap body) {
        int submit = doSubmit(appName, name, body);
        if (submit>0) {
            String sqlKey = "key." + body.getStr("sqlKey");
            SqlHolder.addSqlSetting(sqlKey, body.getStr("sqlValue"),true);
            SysCacheEnums.SQL.evict(body.getStr("sqlKey"));
        }
        return submit > 0 ? R.success(submit==1?"新增成功":"更新成功") : R.fail("操作失败");
    }

    @PostMapping(appName+"/remove_"+name)
    @PreAuth(AuthFun.IS_ADMINISTRATOR)
    public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
        int remove = doDelete(appName, name, ids);
        if (remove>0) {
            SqlHolder.reLoad();
            SysCacheEnums.SQL.clear();
        }
        return remove > 0 ? R.success("删除成功") : R.fail("操作失败");
    }
}

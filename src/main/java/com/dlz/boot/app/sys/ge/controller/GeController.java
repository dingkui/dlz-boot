package com.dlz.boot.app.sys.ge.controller;

import com.dlz.boot.app.sys.auth.aspect.AuthFun;
import com.dlz.boot.comm.api.R;
import com.dlz.comm.cache.CacheUtil;
import com.dlz.comm.json.JSONMap;
import com.dlz.framework.db.modal.para.SqlKeyExcute;
import com.dlz.framework.db.modal.para.SqlKeyQuery;
import com.dlz.framework.db.modal.result.Page;
import com.dlz.framework.db.modal.result.ResultMap;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 通用控制器
 */
@RestController
@RequestMapping("/ge")
public class GeController extends BaseGeController {
    @GetMapping("/{appName}/option_{name}")
    @ApiOperationSupport(order = 1)
    @ApiOperation(value = "根据模块画面配置")
    public R<String> option(@PathVariable String appName, @PathVariable String name) {
        return R.data(getOption(appName, name));
    }

    @GetMapping("/{appName}/detail_{name}")
    @ApiOperationSupport(order = 2)
    @ApiOperation(value = "根据ID取得模块明细")
    public R<ResultMap> detail(@PathVariable String appName, @PathVariable String name,@Valid @NotNull String id) {
        return  R.data(getDetail(appName, name, id));
    }

    @PostMapping("/{appName}/list_{name}")
    @ApiOperationSupport(order = 3)
    @ApiOperation(value = "取得模块列表")
    public R<Page<ResultMap>> list(@PathVariable String appName, @PathVariable String name,@RequestBody QueryDto query) {
        return R.data(getPage(appName, name, query));
    }

    @PostMapping("/{appName}/submit_{name}")
    @ApiOperationSupport(order = 4)
    @ApiOperation(value = "更新或新增模块数据")
    public R submit(@PathVariable String appName, @PathVariable String name, @Valid @NotNull @RequestBody JSONMap body) {
        int i = doSubmit(appName, name, body);
        return i > 0 ? R.success(i==1?"新增成功":"更新成功") : R.fail("操作失败");
    }

    @PostMapping("/{appName}/add_{name}")
    @ApiOperationSupport(order = 4)
    @ApiOperation(value = "新增模块数据")
    public R add(@PathVariable String appName, @PathVariable String name, @Valid @NotNull @RequestBody JSONMap body) {
        return doInsert(appName, name, body) > 0 ? R.success("新增成功") : R.fail("新增失败");
    }
    @PostMapping("/{appName}/update_{name}")
    @ApiOperationSupport(order = 4)
    @ApiOperation(value = "更新模块数据")
    public R update(@PathVariable String appName, @PathVariable String name, @Valid @NotNull @RequestBody JSONMap body) {
        return doUpdate(appName, name, body) == 1 ? R.success("更新成功") : R.fail("更新失败");
    }

    @PostMapping("/{appName}/remove_{name}")
    @ApiOperationSupport(order = 5)
    @ApiOperation(value = "传入ID集合删除模块")
    public R remove(@PathVariable String appName, @PathVariable String name, @ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
        int i = doDelete(appName, name, ids);
        return i > 0 ? R.success("删除成功") : R.fail("操作失败");
    }


    private SqlKeyQuery getParaMap(String key, JSONMap paras, Page page) {
        AuthFun.checkSqlPermision(key);
        String sqlKey = "key." + key;
        SqlKeyQuery paraMap = new SqlKeyQuery(sqlKey);
        if (paras != null) {
            paraMap.addParas(paras);
        }
        if (page != null) {
            paraMap.setPage(page);
        }
        return paraMap;
    }

    private SqlKeyExcute getParaMap(String key, JSONMap paras) {
        AuthFun.checkSqlPermision(key);
        String sqlKey = "key." + key;
        SqlKeyExcute paraMap = new SqlKeyExcute(sqlKey);
        if (paras != null) {
            paraMap.addParas(paras);
        }
        return paraMap;
    }

    @PostMapping("/list/{key}")
    @ApiOperationSupport(order = 6)
    @ApiOperation(value = "执行sql查询-列表")
    public R<List<ResultMap>> keyList(@PathVariable String key, @RequestBody QueryDto query) {
        return R.data(commService.getMapList(getParaMap(key, query.param, query.page)));
    }
    @PostMapping("/one/{key}")
    @ApiOperationSupport(order = 7)
    @ApiOperation(value = "执行sql查询-单条")
    public R<ResultMap> keyOne(@PathVariable String key, @RequestBody QueryDto query) {
        return R.data(commService.getMap(getParaMap(key, query.param, query.page)));
    }
    @PostMapping("/page/{key}")
    @ApiOperationSupport(order = 8)
    @ApiOperation(value = "执行sql查询-分页")
    public R<Page<ResultMap>> keyPage(@PathVariable String key, @RequestBody QueryDto query) {
        return R.data(commService.getPage(getParaMap(key, query.param, query.page)));
    }
    @PostMapping("/do/{key}")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "执行sql数据库更新")
    public R<Integer> excute(@PathVariable String key, @RequestBody JSONMap para) {
        return R.data(commService.excute(getParaMap(key, para)));
    }
}

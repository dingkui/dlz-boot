package com.dlz.boot.app.sys.ge.code;

import com.dlz.boot.app.sys.ge.entity.Datasource;
import com.dlz.boot.base.api.BaseDbController;
import com.dlz.boot.base.api.Query;
import com.dlz.boot.base.api.R;
import com.dlz.boot.base.auth.annotation.PreAuth;
import com.dlz.db.DB;
import com.dlz.db.model.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 数据源配置表 控制器
 *
 * @author dk
 */
@RestController
@AllArgsConstructor
@RequestMapping("/ge/code/datasource")
@Api(value = "数据源配置表", tags = "数据源配置表接口")
@PreAuth("isAdministrator()")
public class DatasourceController extends BaseDbController {

    /**
     * 详情
     */
    @GetMapping("/detail")
    @ApiOperation(value = "详情", notes = "传入datasource")
    public R<Datasource> detail(Datasource datasource) {
        return R.data(DB.pojo.selectById(Datasource.class, datasource.getId()));
    }

    /**
     * 分页 数据源配置表
     */
    @GetMapping("/list")
    @ApiOperation(value = "分页", notes = "传入datasource")
    public R<Page<Datasource>> list(Datasource datasource, Query query) {
        return R.data(mkQuery(datasource, query).queryBeanPage());
    }

    /**
     * 新增 数据源配置表
     */
    @PostMapping("/save")
    @ApiOperation(value = "新增", notes = "传入datasource")
    public R save(@Valid @RequestBody Datasource datasource) {
        return R.status(DB.pojo.save(datasource) !=null);
    }

    /**
     * 修改 数据源配置表
     */
    @PostMapping("/update")
    @ApiOperation(value = "修改", notes = "传入datasource")
    public R update(@Valid @RequestBody Datasource datasource) {
        DB.pojo.updateById(datasource);
        return R.status(true);
    }

    /**
     * 新增或修改 数据源配置表
     */
    @PostMapping("/submit")
    @ApiOperation(value = "新增或修改", notes = "传入datasource")
    public R submit(@Valid @RequestBody Datasource datasource) {
        datasource.setUrl(datasource.getUrl().replace("&amp;", "&"));
        return R.status(DB.pojo.save(datasource) !=null);
    }

    /**
     * 删除 数据源配置表
     */
    @PostMapping("/remove")
    @ApiOperation(value = "逻辑删除", notes = "传入ids")
    public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
        return R.status(DB.pojo.deleteByIds(Datasource.class, ids)>0);
    }

    /**
     * 数据源列表
     */
    @GetMapping("/select")
    @ApiOperation(value = "下拉数据源", notes = "查询列表")
    public R<List<Datasource>> select() {
        List<Datasource> list = DB.pojo.selectWrapper(Datasource.class).setAllowFullQuery(true).queryBeanList();
        return R.data(list);
    }

}

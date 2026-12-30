package com.dlz.boot.app.sys.ge.code;

import com.dlz.boot.app.sys.ge.entity.Code;
import com.dlz.boot.app.sys.ge.entity.Datasource;
import com.dlz.boot.app.sys.ge.code.support.DlzCodeGenerator;
import com.dlz.boot.app.sys.ge.code.support.GeRegistration;
import com.dlz.boot.base.auth.annotation.PreAuth;
import com.dlz.boot.base.api.BaseDbController;
import com.dlz.boot.base.api.Query;
import com.dlz.boot.base.api.R;
import com.dlz.boot.base.util.function.Func;
import com.dlz.db.DB;
import com.dlz.db.model.Page;
import io.swagger.annotations.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Parameter;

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
@Api(value = "代码生成", tags = "代码生成")
@PreAuth("isAdministrator()")
public class CodeController extends BaseDbController {

    @Value("${dlz.boot.app.code.generate-sys-menu:false}")
    private boolean generateSysMenu;

    /**
     * 详情
     */
    @GetMapping("/ge/code/detail")
    @ApiOperation(value = "详情", notes = "传入code")
    public R<Code> detail(Code code) {
        return R.data(DB.pojo.selectById(Code.class, code.getId()));
    }

    /**
     * 分页
     */
    @GetMapping("/ge/code/list")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "codeName", value = "模块名", paramType = "query", dataType = "string"),
        @ApiImplicitParam(name = "tableName", value = "表名", paramType = "query", dataType = "string"),
        @ApiImplicitParam(name = "modelName", value = "实体名", paramType = "query", dataType = "string")
    })
    @ApiOperation(value = "分页", notes = "传入code")
    public R<Page<Code>> list(@Parameter(hidden = true) @RequestParam Map<String, Object> code, Query query) {
        return R.data(mkQuery(Code.class,query,code).queryBeanPage());
    }

    /**
     * 新增或修改
     */
    @PostMapping("/ge/code/submit")
    @ApiOperation(value = "新增或修改", notes = "传入code")
    public R submit(@Valid @RequestBody Code code) {
        return R.status(DB.pojo.save(code)!=null);
    }

    /**
     * 删除
     */
    @PostMapping("/ge/code/remove")
    @ApiOperation(value = "删除", notes = "传入ids")
    public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam("ids") String ids) {
        return R.status(DB.pojo.deleteByIds(Code.class,ids)>0);
    }

    /**
     * 复制
     */
    @PostMapping("/ge/code/copy")
    @ApiOperation(value = "复制", notes = "传入id")
    public R<Long> copy(@ApiParam(value = "主键", required = true) @RequestParam("id") Long id) {
        Code code = DB.pojo.selectById(Code.class,id);
        if (code == null) return R.fail("代码配置不存在");
        code.setId(null);
        code.setName(null);
        code.setColumns(null);
        code.setOptions(null);
        code.setTablePrefix(null);
        code.setCodeName(code.getCodeName() + "-copy");
        return R.data(DB.pojo.insert(code).getId());
    }

    @PostMapping("/ge/code/gen-code")
    @ApiOperation("按配置生成 DLZ-DB 源码")
    public R<?> genCode(@RequestParam("ids") List<Long> ids) {
        return generate(ids, false, generateSysMenu);
    }

    /** GE 和当前应用共享业务库。没有配置输出目录时，只写入 GE 元数据。 */
    @PostMapping("/ge/code/gen")
    @ApiOperation("生成 GE 选项、自定义查询和权限")
    public R<?> generateGe(@RequestParam("ids") List<Long> ids,
                           @RequestParam(value = "menu", defaultValue = "true") boolean menu) {
        return generate(ids, true, menu);
    }

    private R<?> generate(List<Long> ids, boolean ge, boolean menu) {
        if (ids == null || ids.isEmpty()) return R.fail(400, "请选中代码配置");
        List<Code> codes = DB.pojo.selectWrapper(Code.class).in(Code::getId, ids).queryBeanList();
        if (codes.size() != ids.stream().distinct().count()) return R.fail(400, "部分代码配置不存在");
        List<String> generated = new ArrayList<>();
        for (Code code : codes) {
            if (!StringUtils.hasText(code.getServiceName())) return R.fail(400, "请配置服务名");
            if (!StringUtils.hasText(code.getTableName())) return R.fail(400, "请配置目标表名");
            if (!ge && !StringUtils.hasText(code.getApiPath())) return R.fail(400, "请配置后端输出目录");
            DlzCodeGenerator generator = new DlzCodeGenerator();
            if (!ge && code.getDatasourceId() != null) {
                Datasource source = DB.pojo.selectById(Datasource.class, code.getDatasourceId());
                if (source == null || !StringUtils.hasText(source.getUrl())) return R.fail(400, "生成数据源不存在或缺少地址");
                generator.setDriverName(source.getDriverClass());
                generator.setUrl(source.getUrl());
                generator.setUsername(source.getUsername());
                generator.setPassword(source.getPassword());
            }
            generator.setGe(ge);
            generator.setGenerateSysMenu(menu);
            generator.setCodeName(code.getCodeName());
            generator.setServiceName(code.getServiceName());
            generator.setResource(ge ? code.getName() : null);
            generator.setPackageName(StringUtils.hasText(code.getPackageName()) ? code.getPackageName()
                    : "com.dlz.boot.app." + code.getServiceName().replace('-', '_'));
            generator.setPackageDir(code.getApiPath());
            generator.setPackageWebDir(code.getWebPath());
            generator.setTablePrefix(StringUtils.hasText(code.getTablePrefix())
                    ? Func.toStrArray(code.getTablePrefix()) : new String[]{code.getServiceName() + "_"});
            generator.setIncludeTables(Func.toStrArray(code.getTableName()));
            if (generator.getIncludeTables().length == 0) return R.fail(400, "请配置有效的目标表名");
            generator.setHasSuperEntity(Integer.valueOf(2).equals(code.getBaseMode()));
            generator.setHasWrapper(Integer.valueOf(2).equals(code.getWrapMode()));
            for (var output : generator.generate(StringUtils.hasText(code.getApiPath()))) {
                if (ge) GeRegistration.register(code, output.resource(), output.option(), output.sql(), menu);
                generated.add(output.resource());
            }
        }
        return R.data(generated);
    }
}

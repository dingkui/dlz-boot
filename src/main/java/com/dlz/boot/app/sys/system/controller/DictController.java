package com.dlz.boot.app.sys.system.controller;

import com.dlz.boot.app.comm.base.BaseController;
import com.dlz.boot.app.comm.base.Query;
import com.dlz.boot.app.sys.system.cache.DictCache;
import com.dlz.boot.app.sys.system.cache.SysCacheEnums;
import com.dlz.boot.app.sys.system.dto.DictDto;
import com.dlz.boot.app.sys.system.entity.Dict;
import com.dlz.boot.app.sys.system.service.IDictService;
import com.dlz.boot.app.sys.system.vo.DictVO;
import com.dlz.boot.app.sys.system.wrapper.DictWrapper;
import com.dlz.boot.comm.api.R;
import com.dlz.boot.comm.constant.Const;
import com.dlz.db.modal.DB;
import com.dlz.db.modal.result.Page;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.*;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 控制器
 *
 * @author dk
 */
@RestController
@AllArgsConstructor
@RequestMapping(Const.AppName.SYSTEM_NAME + "/dict")
@Api(value = "字典", tags = "字典")
public class DictController extends BaseController {

    private final IDictService dictService;

    /**
     * 详情
     */
    @GetMapping("/detail")
    @ApiOperationSupport(order = 1)
    @ApiOperation(value = "详情", notes = "传入dict")
    public R<DictVO> detail(Dict dict) {
        Dict detail = DB.Pojo.select(dict).queryBean();
        return R.data(DictWrapper.build().entityVO(detail));
    }

    /**
     * 列表
     */
    @GetMapping("/list")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "code", value = "字典编号", paramType = "query", dataType = "string"),
            @ApiImplicitParam(name = "dictValue", value = "字典名称", paramType = "query", dataType = "string")
    })
    @ApiOperationSupport(order = 2)
    @ApiOperation(value = "列表", notes = "传入dict")
    public R<List<DictVO>> list(@ApiIgnore @RequestParam Map<String, Object> dict) {
        List<Dict> list = DB.Pojo.select(Dict.class).auto(dict).orderByAsc(Dict::getSort).queryBeanList();
        return R.data(DictWrapper.build().listNodeVO(list));
    }

    /**
     * 顶级列表
     */
    @GetMapping("/parent-list")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "code", value = "字典编号", paramType = "query", dataType = "string"),
            @ApiImplicitParam(name = "dictValue", value = "字典名称", paramType = "query", dataType = "string")
    })
    @ApiOperationSupport(order = 3)
    @ApiOperation(value = "列表", notes = "传入dict")
    public R<Page<DictVO>> parentList(@ApiIgnore @RequestParam Map<String, Object> dict, Query query) {
        return R.data(DB.Pojo.select(Dict.class)
                .eq(Dict::getParentId, Const.DlzConstant.TOP_PARENT_ID)
                .auto(dict)
                .page(query.toPage())
                .orderByAsc(Dict::getSort)
                .queryBeanPage()
                .cover(dictItem -> DictWrapper.build().entityVO(dictItem)));
    }

    /**
     * 子列表
     */
    @GetMapping("/child-list")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "code", value = "字典编号", paramType = "query", dataType = "string"),
            @ApiImplicitParam(name = "dictValue", value = "字典名称", paramType = "query", dataType = "string"),
            @ApiImplicitParam(name = "parentId", value = "字典名称", paramType = "query", dataType = "string")
    })
    @ApiOperationSupport(order = 4)
    @ApiOperation(value = "列表", notes = "传入dict")
    public R<List<DictVO>> childList(@ApiIgnore @RequestParam Map<String, Object> dict, @RequestParam(required = false, defaultValue = "-1") Long parentId) {
        if (parentId < 0) {
            return R.data(new ArrayList<>());
        }
        dict.remove("parentId");
        final Dict byId = DictCache.getById(parentId);
        List<Dict> list = DB.Pojo.select(Dict.class)
                .eq(Dict::getCode, byId.getCode())
                .ne(Dict::getId, parentId)
                .orderByAsc(Dict::getSort)
                .queryBeanList();
        return R.data(DictWrapper.build().listNodeVO(list));
    }

    /**
     * 获取字典树形结构
     */
    @GetMapping("/tree")
    @ApiOperationSupport(order = 5)
    @ApiOperation(value = "树形结构", notes = "树形结构")
    public R<List<DictVO>> tree() {
        List<DictVO> tree = dictService.tree();
        return R.data(tree);
    }

    /**
     * 获取字典树形结构
     */
    @GetMapping("/parent-tree")
    @ApiOperationSupport(order = 5)
    @ApiOperation(value = "树形结构", notes = "树形结构")
    public R<List<DictVO>> parentTree() {
        List<DictVO> tree = dictService.parentTree();
        return R.data(tree);
    }

    /**
     * 新增或修改
     */
    @PostMapping("/submit")
    @ApiOperationSupport(order = 6)
    public R submit(@Valid @RequestBody Dict dict) {
        SysCacheEnums.DICT.clear();
        return R.status(dictService.submit(dict));
    }


    /**
     * 删除
     */
    @PostMapping("/remove")
    @ApiOperationSupport(order = 7)
    @ApiOperation(value = "删除", notes = "传入ids")
    public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
        SysCacheEnums.DICT.clear();
        return R.status(dictService.removeDict(ids));
    }

    /**
     * 获取字典
     */
    @GetMapping("/dictionary")
    @ApiOperationSupport(order = 8)
    @ApiOperation(value = "获取字典", notes = "获取字典")
    public R<List<Dict>> dictionary(String code) {
        return R.data(DictCache.of(code).getList());
    }

    /**
     * 获取字典树
     */
    @GetMapping("/dictionary-tree")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "获取字典树", notes = "获取字典树")
    public R<List<DictVO>> dictionaryTree(String code) {
        return R.data(DictWrapper.build().listNodeVO(DictCache.of(code).getList()));
    }

    /**
     * 获取字典  [{label:"名称1",value:"1"}]
     */
    @GetMapping("/single")
    @ApiOperationSupport(order = 10)
    @ApiOperation(value = "获取字典label-value", notes = "获取字典")
    public List<DictDto> single(String code) {
        return DictCache.of(code)
                .getList()
                .stream()
                .map(item -> new DictDto(item.getDictKey(), item.getDictValue()))
                .collect(Collectors.toList());
    }
}

package com.dlz.boot.app.sys.ge.controller;

import com.dlz.boot.app.sys.ge.entity.Code;
import com.dlz.boot.app.sys.system.entity.Menu;
import com.dlz.boot.comm.api.R;
import com.dlz.boot.comm.constant.Const;
import com.dlz.boot.comm.utils.StringUtil;
import com.dlz.comm.consts.Charsets;
import com.dlz.comm.json.JSONMap;
import com.dlz.comm.util.FileUtil;
import com.dlz.comm.util.JacksonUtil;
import com.dlz.comm.util.StringUtils;
import com.dlz.comm.util.VAL;
import com.dlz.framework.db.helper.bean.ColumnInfo;
import com.dlz.framework.db.helper.bean.TableInfo;
import com.dlz.framework.db.helper.support.SqlHelper;
import com.dlz.framework.db.holder.DBHolder;
import com.dlz.framework.db.modal.DB;
import com.dlz.framework.db.modal.para.WrapperQuery;
import com.dlz.framework.db.util.DbConvertUtil;
import com.dlz.framework.holder.SpringHolder;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * 通用控制器
 */
@RestController
@RequestMapping("/ge/code")
@Slf4j
public class CodeController extends BaseGeController {
    /**
     * 复制
     */
    @PostMapping("/copy")
    @ApiOperationSupport(order = 5)
    @ApiOperation(value = "复制", notes = "传入id")
    public R<Long> copy(@ApiParam(value = "主键", required = true) @RequestParam Long id) {
        Code code = WrapperQuery.wrapper(Code.class).eq(Code::getId, id).queryBean();
        code.setId(null);
        code.setCodeName(code.getCodeName() + "-copy");
        code.setColumns(null);
        code.setTablePrefix(null);
        code.setName(null);
        return R.data(DB.insert(code).insertWithAutoKey());
    }

    /**
     * 代码生成
     */
    @PostMapping("/gen")
    @ApiOperationSupport(order = 6)
    @ApiOperation(value = "代码生成", notes = "传入ids")
    public R genCode(@ApiParam(value = "主键集合", required = true) @RequestParam String ids, @RequestParam(defaultValue = "sword") String system) {
        SqlHelper sqlHelper = SpringHolder.getBean(SqlHelper.class);

        List<VAL.VAL3<String, String, String>> ops = new ArrayList<>();
        ops.add(VAL.of("view", "查看", "eicon el-icon-view"));
        ops.add(VAL.of("add", "新增", "eicon el-icon-plus"));
        ops.add(VAL.of("edit", "编辑", "eicon el-icon-edit"));
        ops.add(VAL.of("delete", "删除", "eicon el-icon-delete"));

        WrapperQuery.wrapper(Code.class).in(Code::getId, ids).queryBeanList().forEach(code -> {
            TableInfo tableInfo = sqlHelper.getTableInfo(code.getTableName());
            String tableName = tableInfo.getTableName();
            String serviceName = code.getServiceName();
            String codeName = code.getCodeName();
            String tablePrefix = StringUtils.isBlank(code.getTablePrefix())? serviceName+"_": code.getTablePrefix();
            List<ColumnInfo> columns = tableInfo.getColumnInfos();
            String tableComment = tableInfo.getTableComment();
            String tableNameCn = codeName;
            String beanName = StringUtils.isBlank(code.getName())? DbConvertUtil.toFieldName(tableName.substring(tablePrefix.length())):code.getName();
            String beanClassName = StringUtil.firstCharToUpper(beanName);
            String packageName = "com.dlz.boot.app." + serviceName + ".entity";
            String viewPath = "/" + serviceName + "/" + beanName;

            //1.gen java
            save(() -> {
                Set<Class<?>> imports = new HashSet<>();
                columns.forEach(columnInfo -> {
                    String clas = columnInfo.getJavaType().getName();
                    if (!clas.startsWith("java.lang")) {
                        imports.add(columnInfo.getJavaType());
                    }
                });
                String beanField = getTpl("beanField");
                return getTpl("bean")
                        .replaceAll("#PACKAGE#", packageName)
                        .replaceAll("#imports#", imports.stream().map(i -> "import " + i.getName()).collect(Collectors.joining(";\n"))+";\n")
                        .replaceAll("#TableName#", tableName)
                        .replaceAll("#TableComment#", tableComment)
                        .replaceAll("#codeName#", codeName)
                        .replaceAll("#beanClassName#", beanClassName)
                        .replaceAll("#Columns#", columns.stream()
                                .filter(columnInfo -> !columnInfo.getColumnName().toLowerCase(Locale.ROOT).equals("id")).map(columnInfo ->
                                {
                                    Class<?> javaType = columnInfo.getJavaType();
                                    String columnComment = columnInfo.getColumnComment();
                                    String columnName = columnInfo.getColumnName();
                                    String columnType = columnInfo.getColumnType();
                                    return beanField
                                            .replaceAll("#ColumnComment#", columnComment+" "+columnName+":"+columnType)
                                            .replaceAll("#cType#", javaType.getSimpleName())
                                            .replaceAll("#cName#", DbConvertUtil.toFieldName(columnName));
                                }
                        ).collect(Collectors.joining("\n\n")));
            }, code.getApiPath() + "/src/main/java/" + packageName.replaceAll("\\.", "/") + "/" + beanClassName + ".java", false);

            String columnsStr = columns.stream().map(columnInfo -> {
                String columnComment = columnInfo.getColumnComment();
                int settingIndex = columnComment.indexOf(" ");
                String columnNameCn = settingIndex > -1 ? columnComment.substring(0, settingIndex) : columnComment;
                String sets = settingIndex > -1 ? columnComment.substring(settingIndex + 1) : null;
                String columnName = columnInfo.getColumnName();
                JSONMap columnMap = new JSONMap("label", columnNameCn, "prop", DbConvertUtil.toFieldName(columnName));
                if(columnInfo.getJavaType()== Date.class){
                    columnMap.set("type", "date");
                    columnMap.set("format", "YYYY-MM-DD");
                    columnMap.set("valueFormat", "YYYY-MM-DD");
                }
                if (sets != null && JacksonUtil.isJsonObj(sets)) {
                    columnMap.putAll(new JSONMap(sets));
                }
                return columnMap.toString().replaceAll("\"(\\w+)\":","$1:");
            }).collect(Collectors.joining(",\n    "));

            //2.gen web
            save(() -> getTpl("vue")
                            .replaceAll("#serviceName#", serviceName)
                            .replaceAll("#TableName#", tableName)
                            .replaceAll("#TableComment#", tableComment)
                            .replaceAll("#beanName#", beanName)
                            .replaceAll("#column#", columnsStr)
                            .replaceAll("#columnDesc#", columns.stream().map(columnInfo -> {
                                String columnComment = columnInfo.getColumnComment();
                                String columnName = columnInfo.getColumnName();
                                String tp = columnInfo.getJavaType().getSimpleName();
                                return DbConvertUtil.toFieldName(columnName)+":"+columnName + " "+tp+" "+columnComment;
                            }).collect(Collectors.joining(",\n * ")))
                    , code.getWebPath() + "/src/views" + viewPath + ".vue", true);


            //3.gen menu
            save(() -> true,
                    () -> {
                        Long menuId = DB.select(Menu.class, Menu::getId)
                                .eq(Menu::getCode, beanName)
                                .eq(Menu::getIsDeleted, 0)
                                .queryLong();
                        if(menuId==null){
                            Long menuIdTop = DB.select(Menu.class, Menu::getId)
                                    .eq(Menu::getCode, serviceName)
                                    .eq(Menu::getIsDeleted, 0)
                                    .queryLong();

                            Menu menu = new Menu();
                            menu.setId(null);
                            menu.setParentId(menuIdTop==null? Const.DlzConstant.TOP_PARENT_ID:menuIdTop);
                            menu.setCode(beanName);
                            menu.setName(tableNameCn);
                            menu.setAlias(beanName);
//                        menu.setPath("/ge" + viewPath);
                            menu.setPath(viewPath);
                            menu.setSource("iconfont icon-biaoge");
                            menu.setSort(0);
                            menu.setCategory(1);
                            menu.setAction(0);
                            menu.setIsOpen(1);
                            menu.setIsDeleted(0);
                            DB.insert(menu).excute();
                            menuId = menu.getId();
                        }
                        for (int i = 0; i < ops.size(); i++) {
                            VAL.VAL3<String, String, String> op = ops.get(i);
                            Long subMenuId = DB.select(Menu.class, Menu::getId)
                                    .eq(Menu::getCode, beanName + "_" + op.v1)
                                    .eq(Menu::getParentId, menuId)
                                    .eq(Menu::getIsDeleted, 0)
                                    .queryLong();
                            if(subMenuId==null){
                                Menu opMenu = new Menu();
                                opMenu.setId(null);
                                opMenu.setParentId(menuId);
                                opMenu.setCode(beanName + "_" + op.v1);
                                opMenu.setName(op.v2);
                                opMenu.setAlias(op.v1);
                                opMenu.setPath(viewPath + "/" + op.v1);
                                opMenu.setSource(op.v3);
                                opMenu.setSort(i);
                                opMenu.setCategory(2);
                                opMenu.setAction(2);
                                opMenu.setIsOpen(1);
                                opMenu.setIsDeleted(0);
                                DB.insert(opMenu).insertWithAutoKey();
                            }
                        }
                        DB.delete(Menu.class).eq(Menu::getCode, beanName).eq(Menu::getIsDeleted, 1).excute();
                        return true;
                    }
            );
            //4.gen option
            save(() -> StringUtils.isBlank(code.getOptions()), () -> {
                String option = getTpl("option");
                option = option.replaceAll("#column#", columnsStr);
//                option = JsonFormatter.formatJSON(option);
                int excute = DB.update(Code.class).eq(Code::getId, code.getId())
                        .set(Code::getOptions, option)
                        .set(Code::getName, beanName)
                        .set(Code::getTablePrefix, tablePrefix)
                        .excute();
                return excute > 0;
            });
        });
        return R.success("代码生成成功");
    }

    @Autowired
    private ResourceLoader resourceLoader;

    private String getTpl(String tplName) {
        Resource resource = resourceLoader.getResource("classpath:tpl/" + tplName + ".tpl");

        if (!resource.exists()) {
            log.warn("模板文件不存在: {}.tpl", tplName);
            return "";
        }

        try {
            return StreamUtils.copyToString(resource.getInputStream(), Charsets.UTF_8);
        } catch (IOException e) {
            log.error("模板文件读取失败: {}", tplName, e);
            return "";
        }
    }

    private void save(Supplier<String> content, String filePath, boolean ignore) {
        File file = new File(filePath);
        if (ignore && file.exists()) {
            return;
        }
        if (!file.getParentFile().exists()) {
            file.getParentFile().mkdirs();
        }
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        FileUtil.writeToFile(file, content.get());
    }


    private boolean save(Supplier<Boolean> check, Callable<Boolean> doSave) {
        if (check.get()) {
            try {
                return doSave.call();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return false;
    }
}

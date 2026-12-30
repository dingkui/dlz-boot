package com.dlz.boot.app.sys.ge.controller;

import com.dlz.boot.app.sys.auth.aspect.AuthFun;
import com.dlz.boot.app.sys.system.cache.SysCacheEnums;
import com.dlz.boot.base.api.BaseDbController;
import com.dlz.db.DB;
import com.dlz.db.model.Page;
import com.dlz.db.model.ResultMap;
import com.dlz.db.internal.holder.SqlHolder;
import com.dlz.kit.cache.CacheHolder;
import com.dlz.kit.cache.ICache;
import com.dlz.kit.cache.MemoryCache;
import com.dlz.kit.exception.ValidateException;
import com.dlz.kit.json.JSONMap;

import java.util.Locale;

/**
 * 通用控制器
 */
public class BaseGeController extends BaseDbController {
    private final static ICache cache = CacheHolder.get("code", new MemoryCache());

    protected void checkPermision(String name, String action) {
        AuthFun.checkPermision(name + "_" + action);
    }

    protected String getTableName(String appName, String name) {
        return cache.getAndSetForever(appName, name, () -> {
            String tableName = DB.jdbc.selectWrapper("select table_name from sys_code where service_name=? and name=? and deleted=0", appName, name).queryStr();
            if(tableName==null){
                tableName =  appName+"_"+name;
            }
            return tableName;
        });
    }

    protected String getTableOptions(String appName, String name) {
        return SysCacheEnums.CODE.get(getTableName(appName, name), () -> DB.jdbc.selectWrapper("select options from sys_code where service_name=? and name=? and deleted=0", appName, name).queryStr());
    }

    protected String getOption(String appName, String name) {
        AuthFun.checkPermision(name);
        return getTableOptions(appName, name);
    }

    protected ResultMap getDetail(String appName, String name, String id) {
        checkPermision(name, "view");
        return DB.table
                .selectWrapper(getTableName(appName, name))
                .eq("id", id).queryOne();
    }

    protected Page<ResultMap> getPage(String appName, String name, QueryDto query) {
        AuthFun.checkPermision(name);
        JSONMap param = query.param;
        return DB.table.selectWrapper(getTableName(appName, name))
                .auto(param)
                .page(query.page)
                .setAllowFullQuery(true)
                .queryPage();
    }

    protected Long doInsert(String appName, String name, JSONMap body) {
        String tableName = getTableName(appName, name);
        checkPermision(name, "add");
        final Long re = DB.table.insertWrapper(tableName).value(body).insertWithAutoKey();
        clearSystemCache(appName, name);
        return re;
    }

    protected void clearSystemCache(String appName, String name) {
        if("sys".equals(appName)){
            try {
                final SysCacheEnums sysCacheEnums = SysCacheEnums.valueOf(name.toUpperCase(Locale.ROOT));
                sysCacheEnums.clear();
                if(sysCacheEnums==SysCacheEnums.SQL){
                    SqlHolder.loadDbSql();
                }
            }catch (Exception e){
            }
        }
    }

    protected int doUpdate(String appName, String name, JSONMap body) {
        String tableName = getTableName(appName, name);
        Long id = body.getLong("id");
        if (id == null) {
            throw new ValidateException("id不能为空");
        }
        checkPermision(name, "edit");
        final JSONMap map = new JSONMap();
        map.putAll(body);
        map.remove("id");
        final int re = DB.table.updateWrapper(tableName).set(map).eq("id", id).execute();
        clearSystemCache(appName, name);
        return re;
    }

    protected int doSubmit(String appName, String name, JSONMap body) {
        String tableName = getTableName(appName, name);
        Long id = body.getLong("id");
        long cnt = 0;
        int re;
        int action = 1;//0无效 1 新增 2 修改 3 删除
        if (id != null) {
            cnt = DB.table
                    .selectWrapper(tableName)
                    .eq("id", id).count();
        }
        if (cnt > 0) {
            checkPermision(name, "edit");
            re = DB.table
                    .updateWrapper(tableName)
                    .set(body)
                    .eq("id", id)
                    .execute();
            action = 2;
        } else {
            checkPermision(name, "add");
            re = DB.table.insertWrapper(tableName).value(body).execute();
        }
        clearSystemCache(appName, name);
        return re > 0 ? action : 0;
    }

    protected int doDelete(String appName, String name, String ids) {
        checkPermision(name, "delete");
        final int re = DB.table.deleteWrapper(getTableName(appName, name))
                .in("id", ids)
                .execute() > 0 ? 3 : 0;
        clearSystemCache(appName, name);
        return re;
    }
}

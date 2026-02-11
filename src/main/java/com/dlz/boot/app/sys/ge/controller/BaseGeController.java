package com.dlz.boot.app.sys.ge.controller;

import com.dlz.boot.app.comm.base.BaseController;
import com.dlz.boot.app.sys.auth.aspect.AuthFun;
import com.dlz.boot.app.sys.system.cache.SysCacheEnums;
import com.dlz.comm.cache.CacheHolder;
import com.dlz.comm.cache.ICache;
import com.dlz.comm.cache.MemoryCache;
import com.dlz.comm.exception.ValidateException;
import com.dlz.comm.json.JSONMap;
import com.dlz.db.holder.SqlHolder;
import com.dlz.db.modal.DB;
import com.dlz.db.modal.result.Page;
import com.dlz.db.modal.result.ResultMap;
import com.dlz.db.service.ICommService;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Locale;

/**
 * 通用控制器
 */
public class BaseGeController extends BaseController {
    private final static ICache cache = CacheHolder.get("code", new MemoryCache());

    @Autowired
    protected ICommService commService;

    protected void checkPermision(String name, String action) {
        AuthFun.checkPermision(name + "_" + action);
    }

    protected String getTableName(String appName, String name) {
        return cache.getAndSetForever(appName, name, () -> {
            String tableName = commService.getStr("select table_name from sys_code where service_name=? and name=?", appName, name);
            if(tableName==null){
                tableName =  appName+"_"+name;
            }
            return tableName;
        });
    }

    protected String getTableOptions(String appName, String name) {
        return SysCacheEnums.CODE.get(getTableName(appName, name), () -> commService.getStr("select options from sys_code where service_name=? and name=?", appName, name));
    }


    protected String getOption(String appName, String name) {
        AuthFun.checkPermision(name);
        return getTableOptions(appName, name);
    }


    protected ResultMap getDetail(String appName, String name, String id) {
        checkPermision(name, "view");
        return DB.Table
                .select(getTableName(appName, name))
                .eq("id", id).queryOne();
    }

    protected Page<ResultMap> getPage(String appName, String name, QueryDto query) {
        AuthFun.checkPermision(name);
        JSONMap param = query.param;
        return DB.Table.select(getTableName(appName, name))
                .auto(param)
                .page(query.page)
                .setAllowFullQuery(true)
                .queryPage();
    }

    protected Long doInsert(String appName, String name, JSONMap body) {
        String tableName = getTableName(appName, name);
        checkPermision(name, "add");
        final Long re = DB.Table.insert(tableName).value(body).insertWithAutoKey();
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
        final int re = DB.Table.update(tableName).set(map).eq("id", id).execute();
        clearSystemCache(appName, name);
        return re;
    }

    protected int doSubmit(String appName, String name, JSONMap body) {
        String tableName = getTableName(appName, name);
        Long id = body.getLong("id");
        int cnt = 0;
        int re;
        int action = 1;//0无效 1 新增 2 修改 3 删除
        if (id != null) {
            cnt = DB.Table
                    .select(tableName)
                    .eq("id", id).count();
        }
        if (cnt > 0) {
            checkPermision(name, "edit");
            re = DB.Table
                    .update(tableName)
                    .set(body)
                    .eq("id", id)
                    .execute();
            action = 2;
        } else {
            checkPermision(name, "add");
            re = DB.Table.insert(tableName).value(body).execute();
        }
        clearSystemCache(appName, name);
        return re > 0 ? action : 0;
    }

    protected int doDelete(String appName, String name, String ids) {
        checkPermision(name, "delete");
        final int re = DB.Table.delete(getTableName(appName, name))
                .in("id", ids)
                .execute() > 0 ? 3 : 0;
        clearSystemCache(appName, name);
        return re;
    }
}

package com.dlz.boot.app.sys.system.cache;

import com.dlz.comm.cache.CacheUtil;
import com.dlz.comm.cache.ICache;
import com.dlz.framework.holder.SpringHolder;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;

/**
 * 缓存名
 *
 * @author dk
 */
public enum SysCacheEnums {
    MENU,
    USER,
    ROLE,
    DICT,
    DICT_BIZ,
    REGION,
    PARAM,
    DEPT,
    SQL,
    CODE,
    POST;

    final String name;

    SysCacheEnums() {
        this.name = "sys." + this.toString().toLowerCase(Locale.ROOT);
    }
    static {
        SpringHolder.getBean(ICache.class);
    }
    public <T> List<T> getList(String dataKey, Callable<List<T>> valueLoader,Class<T> clazz) {
        return CacheUtil.getList(this.name, dataKey, valueLoader,clazz);
    }

    public <T> T get(String dataKey, Callable<T> valueLoader) {
        return CacheUtil.get(this.name, dataKey, valueLoader);
    }

    public void clear() {
        CacheUtil.clear(this.name);
    }

    public void evict(String dataKey) {
        CacheUtil.evict(this.name, dataKey);
    }
}

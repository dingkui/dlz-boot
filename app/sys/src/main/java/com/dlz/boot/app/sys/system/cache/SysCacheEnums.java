package com.dlz.boot.app.sys.system.cache;

import com.dlz.kit.cache.CacheUtil;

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
    public <T> List<T> getList(String dataKey, Callable<List<T>> valueLoader,Class<T> clazz) {
        return CacheUtil.getList(this.name, dataKey, valueLoader,clazz);
    }

    public <T> T get(String dataKey, Callable<T> valueLoader) {
        return CacheUtil.get(this.name, dataKey, valueLoader);
    }

    public <T> T get(String dataKey, java.lang.reflect.Type type, Callable<T> loader) {
        return CacheUtil.getTyped(name, dataKey, type, loader);
    }

    public void clear() {
        CacheUtil.clear(this.name);
    }

    public void evict(String dataKey) {
        CacheUtil.evict(this.name, dataKey);
    }
}

package com.dlz.boot.app.sys.system.cache;

import com.dlz.boot.app.sys.system.entity.DictBiz;
import com.dlz.db.DB;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 业务字典缓存工具类
 *
 * @author dk
 */
public class DictBizCache {
    private final static Map<String, Dic<DictBiz>> CACHE = new ConcurrentHashMap<>();
    public static Dic<DictBiz> of(String value) {
        return CACHE.computeIfAbsent(value, key -> Dic.of(key, false));
    }
    /**
     * 获取字典实体
     *
     * @param id 主键
     * @return DictBiz
     */
    public static DictBiz getById(Long id) {
        return SysCacheEnums.DICT_BIZ.get("byId:"+id, DictBiz.class, () -> DB.pojo.selectWrapper(DictBiz.class).eq(DictBiz::getId, id).queryBean());
    }

    /**
     * 获取字典集合
     *
     * @param code 字典编号
     * @return List<DictBiz>
     */
    public static List<DictBiz> getList(String code) {
        return of(code).getList();
    }
}

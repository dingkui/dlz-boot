package com.dlz.boot.app.sys.system.cache;

import com.dlz.boot.app.sys.system.entity.Dict;
import com.dlz.boot.app.sys.system.entity.DictBiz;
import com.dlz.db.DB;
import com.dlz.kit.consts.Str;
import com.dlz.kit.util.ValUtil;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 系统字典枚举类
 *
 * @author dk
 */
public class Dic<T extends Dict> {
    private final String code;
    private final SysCacheEnums cache;
    private final String table;
    private final Class<T> tClass;

    private Dic(String value, SysCacheEnums cache) {
        this.code = value;
        this.cache = cache;
        this.table = cache == SysCacheEnums.DICT ? "sys_dict" : "sys_dict_biz";
        this.tClass = (Class<T>) (cache == SysCacheEnums.DICT ? Dict.class : DictBiz.class);
    }

    @Override
    public String toString() {
        return code;
    }

    public static <T extends Dict> Dic<T> of(String value, boolean sys) {
        return new Dic(value, sys ? SysCacheEnums.DICT : SysCacheEnums.DICT_BIZ);
    }

    /**
     * 根据字典key获取字典显示值
     *
     * @param dictKey
     * @return
     */
    public String getValue(String dictKey) {
        return cache.get(code + ":byKey:"+ dictKey, String.class, () -> {
            String value = DB.table.selectWrapper(table).select("dict_value")
                    .eq("code", code)
                    .eq("dict_key", dictKey)
                    .queryStr();
            return value == null ? Str.EMPTY : value;
        });
    }

    /**
     * 根据字典显示值获取字典key
     *
     * @param dictValue
     * @return
     */
    public String getKey(String dictValue) {
        return cache.get(code + ":byVal:"+ dictValue, String.class, () -> {
            String key = DB.table.selectWrapper(table).select("dict_key")
                    .eq("code", code)
                    .eq("dict_value", dictValue)
                    .queryStr();
            return key == null ? Str.EMPTY : key;
        });
    }

    /**
     * 根据字典key获取字典显示值
     *
     * @param key
     * @return
     */
    public String getValue(Number key) {
        return getValue(key.toString());
    }

    /**
     * 根据字典显示值获取字典key
     *
     * @param value
     * @return
     */
    public Integer getIntKey(String value, Integer def) {
        return ValUtil.toInt(getKey(value), def);
    }

    /**
     * 获取字典集合
     *
     * @return List<Dict>
     */
    public List<T> getList() {
        return cache.getList(code, () ->
                DB.table.selectWrapper(table).eq("code", code)
                        .eq(Dict::getIsSealed, 0)
                        .gt(Dict::getParentId, 0)
                        .orderByAsc("sort")
                        .queryList(tClass), tClass);

    }
    /**
     * 获取字典集合
     *
     * @return List<Dict>
     */
    public Map<String,String> asMap() {
        return getList().stream().collect(Collectors.toMap(Dict::getDictValue, Dict::getDictKey));
    }

    /**
     * 获取字典实体
     *
     * @param id 主键
     * @return Dict
     */
    public T getById(Long id) {
        return cache.get("byId:"+id, tClass, () -> DB.pojo.selectWrapper(tClass).eq("id", id).queryBean());
    }
}

package com.dlz.boot.app.sys.system.cache;

import com.dlz.boot.app.sys.system.entity.Dict;
import com.dlz.db.DB;
import com.dlz.kit.util.ValUtil;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 字典缓存工具类
 *
 * @author dk
 */
public class DictCache {
    private final static Map<String, Dic<Dict>> CACHE = new ConcurrentHashMap<>();
    public static Dic<Dict> of(String value) {
        return CACHE.computeIfAbsent(value, key -> Dic.of(key, true));
    }
    public static List<Dict> getList(String value) {
        final Dic<Dict> dictDic = CACHE.get(value);
        return dictDic == null ? ValUtil.toList(DictBizCache.of(value).getList(), Dict.class) :dictDic.getList();
    }
    /**
     * sex 性别
     */
    public static final Dic SEX = of("sex");
    /**
     * 通知类型
     */
    public static final Dic NOTICE = of("notice");
    /**
     * 菜单类型
     */
    public static final Dic MENU_CATEGORY = of("menu_category");
    /**
     * 按钮功能
     */
    public static final Dic BUTTON_FUNC = of("button_func");
    /**
     * 是否
     */
    public static final Dic YES_NO = of("yes_no");
    /**
     * 机构类型
     */
    public static final Dic ORG_CATEGORY = of("org_category");
    /**
     * 数据权限
     */
    public static final Dic DATA_SCOPE_TYPE = of("data_scope_type");
    /**
     * 岗位类型
     */
    public static final Dic POST_CATEGORY = of("post_category");
    /**
     * 行政区划
     */
    public static final Dic REGION = of("region");
    /**
     * 用户平台
     */
    public static final Dic USER_TYPE = of("user_type");

    /**
     * 获取字典实体
     *
     * @param id 主键
     * @return Dict
     */
    public static Dict getById(Long id) {
        return SysCacheEnums.DICT.get("byId:"+id, Dict.class, () -> DB.pojo.selectWrapper(Dict.class).eq(Dict::getId, id).queryBean());
    }
}

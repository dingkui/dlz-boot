package com.dlz.boot.app.sys.system.cache;

import com.dlz.boot.app.sys.system.entity.Region;
import com.dlz.framework.db.modal.DB;

/**
 * 行政区划缓存工具类
 *
 * @author dk
 */
public class RegionCache {
    public static final int PROVINCE_LEVEL = 1;
    public static final int CITY_LEVEL = 2;
    public static final int DISTRICT_LEVEL = 3;
    public static final int TOWN_LEVEL = 4;
    public static final int VILLAGE_LEVEL = 5;

    /**
     * 获取行政区划实体
     *
     * @param code 区划编号
     * @return Param
     */
    public static Region getByCode(String code) {
        return SysCacheEnums.REGION.get("byId:"+code, () -> DB.getById(Region.class,code,"code"));
    }
}

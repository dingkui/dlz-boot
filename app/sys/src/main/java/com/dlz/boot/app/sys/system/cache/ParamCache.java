package com.dlz.boot.app.sys.system.cache;

import com.dlz.boot.app.sys.system.entity.Param;
import com.dlz.db.DB;
import com.dlz.kit.json.JSONMap;
import com.dlz.kit.util.ValUtil;

/**
 * 参数缓存工具类
 *
 * @author dk
 */
public class ParamCache {

    public static final String DEFAULT_PARAM_PASSWORD_RANDOM = "account.passwordRandom";//默认密码参数值
    public static final String DEFAULT_PARAM_PASSWORD = "account.initPassword";//默认密码参数值
    /**
     * 获取参数实体
     *
     * @param id 主键
     * @return Param
     */
    public static Param getById(Long id) {
        return SysCacheEnums.PARAM.get("byId:" + id, Param.class, () -> DB.pojo.selectById(Param.class,id));
    }

    /**
     * 获取参数配置
     *
     * @param paramKey 参数值
     * @return String
     */
    public static String getStr(String paramKey, String defaultValue) {
        String value = SysCacheEnums.PARAM.get("val:" + paramKey, String.class, () -> {
            Param param = DB.pojo.selectWrapper(Param.class).eq(Param::getParamKey, paramKey).queryBean();
            if (ValUtil.isEmpty(param)|| ValUtil.isEmpty(param.getParamValue())) {
                return "";
            }
            return param.getParamValue();
        });
        return ValUtil.isEmpty(value) ? defaultValue : value;
    }

    /**
     * 获取参数配置
     *
     * @param paramKey 参数值
     * @return String
     */
    public static String getStr(String paramKey) {
        return getStr(paramKey, "");
    }

    /**
     * 获取参数配置
     *
     * @param paramKey 参数值
     * @return String
     */
    public static Integer getInt(String paramKey, Integer defaultValue) {
        return ValUtil.toInt(getStr(paramKey, defaultValue.toString()));
    }

    /**
     * 获取参数配置
     *
     * @param paramKey 参数值
     * @return String
     */
    public static JSONMap getMap(String paramKey) {
        return new JSONMap(getStr(paramKey));
    }

}

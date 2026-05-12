package com.dlz.boot.app.comm.constant;

public interface Const {
    /**
     * 基础包
     */
    String BASE_PACKAGES = "com.dlz.boot";
    /**
     * 代码部署于 linux 上，工作默认为 mac 和 Windows
     */
    String OS_NAME_LINUX = "LINUX";

    /**
     * 模块名称
     */
    interface AppName {
        String NAME_PREFIX = "ma-";//应用名前缀
        String DESK_NAME = NAME_PREFIX + "desk";//首页模块名称
        String SYSTEM_NAME = NAME_PREFIX + "system";//系统模块名称
        String USER_NAME = NAME_PREFIX + "user";//用户模块名称
        String LOG_NAME = NAME_PREFIX + "log";//日志模块名称
    }


    interface DlzConstant {
        int DB_NOT_DELETED = 0;//删除状态[0:正常,1:删除]
        Long TOP_PARENT_ID = 0L;//顶级父节点id
        String TOP_PARENT_NAME = "顶级";//顶级父节点名称


        Integer DATA_SCOPE_CATEGORY = 1;//数据权限类型
        Integer API_SCOPE_CATEGORY = 2;//接口权限类

        /**
         * 默认排序字段
         */
        String SORT_FIELD = "sort";
    }
}

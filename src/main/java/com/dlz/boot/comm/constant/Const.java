package com.dlz.boot.comm.constant;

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
        String VERSION = "1.0-SNAPSHOT";//应用版本
        String NAME_PREFIX = "ma-";//应用名前缀
        String DESK_NAME = NAME_PREFIX + "desk";//首页模块名称
        String SYSTEM_NAME = NAME_PREFIX + "system";//系统模块名称
        String USER_NAME = NAME_PREFIX + "user";//用户模块名称
        String LOG_NAME = NAME_PREFIX + "log";//日志模块名称
        String DEVELOP_NAME = NAME_PREFIX + "develop";//开发模块名称
    }

    interface Profile {
        String DEV_CODE = "dev";//开发环境
        String PROD_CODE = "prod";//生产环境
        String TEST_CODE = "test";//测试环境
    }

    /**
     * 事件常量
     */
    interface LogEvent {
        String EVENT_LOG = "log";
        String EVENT_REQUEST = "request";

        String LOG_NORMAL_TYPE = "1";//日志默认状态
    }

    interface Message {
        String DEFAULT_NULL = "暂无承载数据";//默认为空消息
        String DEFAULT_FAILURE = "操作失败";//默认失败消息
        String DEFAULT_UNAUTHORIZED = "签名认证失败";//默认未授权消息
    }

    interface DlzConstant {
        String DEFAULT_PARAM_PASSWORD = "account.initPassword";//默认密码参数值

        String MDC_REQUEST_ID_KEY = "requestId";//mdc request id key
        String MDC_ACCOUNT_ID_KEY = "accountId";//mdc account id key

        int DB_STATUS_NORMAL = 1;//业务状态[1:正常]

        int DB_NOT_DELETED = 0;//删除状态[0:正常,1:删除]
        int DB_IS_DELETED = 1;//删除状态[0:正常,1:删除]

        int DB_ADMIN_NON_LOCKED = 0;//用户锁定状态
        int DB_ADMIN_LOCKED = 1;//用户锁定状态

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

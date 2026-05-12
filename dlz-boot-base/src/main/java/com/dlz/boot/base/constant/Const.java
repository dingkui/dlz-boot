package com.dlz.boot.base.constant;

public interface Const {
    /**
     * 模块名称
     */
    interface AppName {
        String NAME_PREFIX = "ma-";//应用名前缀
        String SYSTEM_NAME = NAME_PREFIX + "system";//系统模块名称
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
        String LOG_NORMAL_TYPE = "1";//日志默认状态
    }

    interface Message {
        String DEFAULT_FAILURE = "操作失败";//默认失败消息
    }

    interface DlzConstant {
        String MDC_REQUEST_ID_KEY = "requestId";//mdc request id key
    }
}

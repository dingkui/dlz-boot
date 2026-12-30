package com.dlz.boot.base.log.event;

import com.dlz.boot.base.log.model.LogUsual;
import com.dlz.boot.base.launch.ServerInfo;
import com.dlz.boot.base.log.utils.LogAbstractUtil;
import com.dlz.boot.base.util.net.WebUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.env.Environment;

/** 用构造器注入本发布器。是否写表由数据库适配器控制。 */
@RequiredArgsConstructor
public class UsualLogPublisher {
    private final ApplicationEventPublisher events;
    private final Environment environment;
    private final ServerInfo serverInfo;

    public void publishEvent(String level, String id, String data) {
        LogUsual log = new LogUsual();
        log.setLogLevel(level);
        log.setLogId(id);
        log.setLogData(data);
        StackWalker.getInstance().walk(frames -> frames.skip(1).findFirst()).ifPresent(caller -> {
            log.setMethodClass(caller.getClassName());
            log.setMethodName(caller.getMethodName());
        });
        LogAbstractUtil.addRequestInfoToLog(WebUtil.getRequest(), log);
        LogAbstractUtil.addOtherInfoToLog(log, environment, serverInfo);
        events.publishEvent(new UsualLogEvent(log));
    }
}

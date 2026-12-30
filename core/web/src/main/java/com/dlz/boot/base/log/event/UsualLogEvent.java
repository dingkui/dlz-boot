package com.dlz.boot.base.log.event;

import com.dlz.boot.base.constant.Const;
import com.dlz.boot.base.log.model.LogUsual;
import org.springframework.context.ApplicationEvent;
import java.util.Map;

public class UsualLogEvent extends ApplicationEvent {
    public UsualLogEvent(LogUsual log) {
        super(Map.of(Const.LogEvent.EVENT_LOG, log));
    }

    public LogUsual getLog() {
        return (LogUsual) ((Map<?, ?>) getSource()).get(Const.LogEvent.EVENT_LOG);
    }
}

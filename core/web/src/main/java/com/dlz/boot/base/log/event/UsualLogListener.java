package com.dlz.boot.base.log.event;

import com.dlz.boot.base.log.db.LogUsualRow;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;

public class UsualLogListener {
    @Async
    @EventListener
    public void saveUsualLog(UsualLogEvent event) {
        LogRowWriter.insert(event.getLog(), new LogUsualRow());
    }
}

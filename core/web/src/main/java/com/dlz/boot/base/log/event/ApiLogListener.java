package com.dlz.boot.base.log.event;

import com.dlz.boot.base.constant.Const;
import com.dlz.boot.base.log.db.LogApiRow;
import org.springframework.scheduling.annotation.Async;
import org.springframework.context.event.EventListener;
import java.util.Map;

public class ApiLogListener {
    @Async
    @EventListener
    public void saveApiLog(ApiLogEvent event) {
        var source = (Map<?, ?>) event.getSource();
        LogRowWriter.insert(source.get(Const.LogEvent.EVENT_LOG), new LogApiRow());
    }
}

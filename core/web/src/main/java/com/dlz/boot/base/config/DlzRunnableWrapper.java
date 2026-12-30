package com.dlz.boot.base.config;

import java.util.Map;
import org.slf4j.MDC;

/** 仅传递 MDC，任务结束后恢复线程原有上下文。 */
public class DlzRunnableWrapper implements Runnable {
    private final Runnable task;
    private final Map<String, String> context = MDC.getCopyOfContextMap();

    public DlzRunnableWrapper(Runnable task) {
        this.task = task;
    }

    @Override
    public void run() {
        var previous = MDC.getCopyOfContextMap();
        try {
            restore(context);
            task.run();
        } finally {
            restore(previous);
        }
    }

    private void restore(Map<String, String> map) {
        if (map == null) {
            MDC.clear();
        } else {
            MDC.setContextMap(map);
        }
    }
}

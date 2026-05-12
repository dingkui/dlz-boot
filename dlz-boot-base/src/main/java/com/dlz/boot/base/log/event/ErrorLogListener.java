package com.dlz.boot.base.log.event;


import com.dlz.boot.base.constant.Const;
import com.dlz.boot.base.launch.ServerInfo;
import com.dlz.boot.base.log.model.LogError;
import com.dlz.boot.base.log.utils.LogAbstractUtil;
import com.dlz.db.modal.DB;
import com.dlz.spring.config.BootConfig;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.scheduling.annotation.Async;

import java.util.Map;

/**
 * 异步监听错误日志事件
 *
 * @author dk
 */
@Slf4j
@AllArgsConstructor
public class ErrorLogListener {

	private final ServerInfo serverInfo;
	private final BootConfig bootConfig;

	@Async
	@Order
	@EventListener(ErrorLogEvent.class)
	public void saveErrorLog(ErrorLogEvent event) {
		Map<String, Object> source = (Map<String, Object>) event.getSource();
		LogError logError = (LogError) source.get(Const.LogEvent.EVENT_LOG);
		LogAbstractUtil.addOtherInfoToLog(logError, bootConfig, serverInfo);
		DB.Pojo.insertOrUpdate(logError);
	}

}

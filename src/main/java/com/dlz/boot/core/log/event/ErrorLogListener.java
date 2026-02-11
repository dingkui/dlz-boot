package com.dlz.boot.core.log.event;


import com.dlz.boot.comm.constant.Const;
import com.dlz.boot.core.launch.props.DlzProperties;
import com.dlz.boot.core.launch.server.ServerInfo;
import com.dlz.boot.core.log.model.LogError;
import com.dlz.boot.core.log.utils.LogAbstractUtil;
import com.dlz.framework.db.modal.DB;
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
	private final DlzProperties dlzProperties;

	@Async
	@Order
	@EventListener(ErrorLogEvent.class)
	public void saveErrorLog(ErrorLogEvent event) {
		Map<String, Object> source = (Map<String, Object>) event.getSource();
		LogError logError = (LogError) source.get(Const.LogEvent.EVENT_LOG);
		LogAbstractUtil.addOtherInfoToLog(logError, dlzProperties, serverInfo);
		DB.insertOrUpdate(logError);
	}

}

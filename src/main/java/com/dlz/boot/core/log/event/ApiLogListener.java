package com.dlz.boot.core.log.event;

import com.dlz.boot.comm.constant.Const;
import com.dlz.boot.core.launch.props.DlzProperties;
import com.dlz.boot.core.launch.server.ServerInfo;
import com.dlz.boot.core.log.model.LogApi;
import com.dlz.boot.core.log.utils.LogAbstractUtil;
import com.dlz.framework.db.modal.DB;
import lombok.AllArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.scheduling.annotation.Async;

import java.util.Map;

/**
 * 异步监听日志事件
 *
 * @author dk
 */
@AllArgsConstructor
public class ApiLogListener {

	private final ServerInfo serverInfo;
	private final DlzProperties dlzProperties;


	@Async
	@Order
	@EventListener(ApiLogEvent.class)
	public void saveApiLog(ApiLogEvent event) {
		Map<String, Object> source = (Map<String, Object>) event.getSource();
		LogApi logApi = (LogApi) source.get(Const.LogEvent.EVENT_LOG);
		LogAbstractUtil.addOtherInfoToLog(logApi, dlzProperties, serverInfo);
		DB.insert(logApi).excute();
	}

}

package com.dlz.boot.base.log.event;

import com.dlz.boot.base.constant.Const;
import com.dlz.boot.base.launch.ServerInfo;
import com.dlz.boot.base.log.model.LogApi;
import com.dlz.boot.base.log.utils.LogAbstractUtil;
import com.dlz.db.modal.DB;
import com.dlz.spring.config.BootConfig;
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
	private final BootConfig bootConfig;


	@Async
	@Order
	@EventListener(ApiLogEvent.class)
	public void saveApiLog(ApiLogEvent event) {
		Map<String, Object> source = (Map<String, Object>) event.getSource();
		LogApi logApi = (LogApi) source.get(Const.LogEvent.EVENT_LOG);
		LogAbstractUtil.addOtherInfoToLog(logApi, bootConfig, serverInfo);
		DB.Pojo.insert(logApi);
	}

}

package com.dlz.boot.base.log.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 实体类
 *
 * @author dk
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class LogApi extends LogAbstract {

	private static final long serialVersionUID = 1L;

	/**
	 * 日志类型
	 */
	private String type;
	/**
	 * 日志标题
	 */
	private String title;
	/**
	 * 执行时间
	 */
	private String time;
    /** 旧表未提供这两列时，事件仍携带执行结果。 */
    private Boolean success;
    private String errorMsg;

}

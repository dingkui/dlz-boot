package com.dlz.boot.base.excel.support;

/**
 * Excel异常处理类
 *
 * @author dk
 */
public class ExcelException extends RuntimeException {
	private static final long serialVersionUID = 1L;

	public ExcelException(String message) {
		super(message);
	}
}

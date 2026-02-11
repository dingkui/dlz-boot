package com.dlz.boot.app.sys.system.excel;

import com.dlz.boot.app.sys.system.service.IUserService;
import com.dlz.boot.core.excel.support.ExcelImporter;
import lombok.RequiredArgsConstructor;

import java.util.List;

/**
 * 用户数据导入类
 *
 * @author dk
 */
@RequiredArgsConstructor
public class UserImporter implements ExcelImporter<UserExcel> {

	private final IUserService service;
	private final Boolean isCovered;

	@Override
	public void save(List<UserExcel> data) {
		service.importUser(data, isCovered);
	}
}

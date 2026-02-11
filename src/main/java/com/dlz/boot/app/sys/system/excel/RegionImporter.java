package com.dlz.boot.app.sys.system.excel;

import com.dlz.boot.app.sys.system.service.IRegionService;
import com.dlz.boot.core.excel.support.ExcelImporter;
import lombok.RequiredArgsConstructor;

import java.util.List;

/**
 * 行政区划数据导入类
 *
 * @author dk
 */
@RequiredArgsConstructor
public class RegionImporter implements ExcelImporter<RegionExcel> {

	private final IRegionService service;
	private final Boolean isCovered;

	@Override
	public void save(List<RegionExcel> data) {
		service.importRegion(data, isCovered);
	}
}

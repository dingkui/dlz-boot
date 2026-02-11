package com.dlz.boot.app.sys.system.service.impl;

import com.dlz.boot.app.sys.system.cache.RegionCache;
import com.dlz.boot.app.sys.system.entity.Region;
import com.dlz.boot.app.sys.system.excel.RegionExcel;
import com.dlz.boot.app.sys.system.service.IRegionService;
import com.dlz.boot.app.sys.system.vo.RegionVO;
import com.dlz.boot.comm.utils.BeanUtil;
import com.dlz.comm.consts.Str;
import com.dlz.comm.exception.ValidateException;
import com.dlz.comm.util.StringUtils;
import com.dlz.framework.db.modal.DB;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 行政区划表 服务实现类
 *
 * @author dk
 */
@Service
public class RegionServiceImpl implements IRegionService {

	@Override
	public boolean submit(Region region) {
		int cnt = DB.query(Region.class).eq(Region::getCode, region.getCode()).count();
		if (cnt > 0) {
			return DB.updateById(region)>0;
		}
		// 设置祖区划编号
		Region parent = RegionCache.getByCode(region.getParentCode());
		if (StringUtils.isNotEmpty(parent) || StringUtils.isNotEmpty(parent.getCode())) {
			String ancestors = parent.getAncestors() +  Str.COMMA + parent.getCode();
			region.setAncestors(ancestors);
		}
		// 设置省、市、区、镇、村
		Integer level = region.getRegionLevel();
		String code = region.getCode();
		String name = region.getName();
		if (level == RegionCache.PROVINCE_LEVEL) {
			region.setProvinceCode(code);
			region.setProvinceName(name);
		} else if (level == RegionCache.CITY_LEVEL) {
			region.setCityCode(code);
			region.setCityName(name);
		} else if (level == RegionCache.DISTRICT_LEVEL) {
			region.setDistrictCode(code);
			region.setDistrictName(name);
		} else if (level == RegionCache.TOWN_LEVEL) {
			region.setTownCode(code);
			region.setTownName(name);
		} else if (level == RegionCache.VILLAGE_LEVEL) {
			region.setVillageCode(code);
			region.setVillageName(name);
		}
		return DB.insert(region).excute()>0;
	}

	@Override
	public boolean removeRegion(String id) {
		int cnt = DB.query(Region.class).eq(Region::getParentCode, id).count();
		if (cnt > 0) {
			throw new ValidateException("请先删除子节点!");
		}
		return DB.removeByIds(Region.class,id,"code")>0;
	}

	@Override
	public List<RegionVO> lazyList(String parentCode, Map<String, Object> param) {
		return DB.sqlSelect("key.region.lazyList").
				addPara("parentCode",parentCode)
				.addParas(param)
				.queryList(RegionVO.class);
	}

	@Override
	public List<RegionVO> lazyTree(String parentCode, Map<String, Object> param) {
		return DB.sqlSelect("key.region.lazyTree").
				addPara("parentCode",parentCode)
				.addParas(param)
				.queryList(RegionVO.class);
	}

	@Override
	public void importRegion(List<RegionExcel> data, Boolean isCovered) {
		data.forEach(regionExcel -> {
			Region region = BeanUtil.copy(regionExcel, Region.class);
			DB.insertOrUpdate(region);
			if (isCovered) {
				DB.insertOrUpdate(region);
			} else {
				DB.insert(region).excute();
			}
		});
	}
}

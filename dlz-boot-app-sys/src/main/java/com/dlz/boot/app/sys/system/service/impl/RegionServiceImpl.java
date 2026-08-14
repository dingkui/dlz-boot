package com.dlz.boot.app.sys.system.service.impl;

import com.dlz.boot.app.sys.system.cache.RegionCache;
import com.dlz.boot.app.sys.system.entity.Region;
import com.dlz.boot.app.sys.system.excel.RegionExcel;
import com.dlz.boot.app.sys.system.service.IRegionService;
import com.dlz.boot.app.sys.system.vo.RegionVO;
import com.dlz.boot.base.util.bean.BeanUtil;
import com.dlz.db.modal.DB;
import com.dlz.kit.consts.Str;
import com.dlz.kit.exception.ValidateException;
import com.dlz.kit.util.StringUtils;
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
        long cnt = DB.pojo.selectWrapper(Region.class).eq(Region::getCode, region.getCode()).count();
        if (cnt > 0) {
            return DB.pojo.updateById(region) != null;
        }
        // 设置祖区划编号
        Region parent = RegionCache.getByCode(region.getParentCode());
        if (StringUtils.isNotEmpty(parent) || StringUtils.isNotEmpty(parent.getCode())) {
            String ancestors = parent.getAncestors() + Str.COMMA + parent.getCode();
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
        return DB.pojo.insert(region) != null;
    }

    @Override
    public boolean removeRegion(String id) {
        long cnt = DB.pojo.selectWrapper(Region.class).eq(Region::getParentCode, id).count();
        if (cnt > 0) {
            throw new ValidateException("请先删除子节点!");
        }
        return DB.pojo.deleteByIds(Region.class, id) > 0;
    }

    @Override
    public List<RegionVO> lazyList(String parentCode, Map<String, Object> param) {
        return DB.sql.selectWrapper("key.region.lazyList")
                .addPara("parentCode", parentCode)
                .addParas(param).page()
                .queryList(RegionVO.class);
    }

    @Override
    public List<RegionVO> lazyTree(String parentCode, Map<String, Object> param) {
        return DB.sql.selectWrapper("key.region.lazyTree")
                .addPara("parentCode", parentCode)
                .addParas(param)
                .queryList(RegionVO.class);
    }

    @Override
    public void importRegion(List<RegionExcel> data, Boolean isCovered) {
        data.forEach(regionExcel -> {
            Region region = BeanUtil.copy(regionExcel, Region.class);
            DB.pojo.save(region);
            if (isCovered) {
                DB.pojo.save(region);
            } else {
                DB.pojo.insert(region);
            }
        });
    }
}

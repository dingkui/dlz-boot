package com.dlz.boot.app.sys.system.service.impl;

import com.dlz.boot.app.sys.system.cache.RegionCache;
import com.dlz.boot.app.sys.system.cache.SysCacheEnums;
import com.dlz.boot.app.sys.system.entity.Region;
import com.dlz.boot.app.sys.system.excel.RegionExcel;
import com.dlz.boot.app.sys.system.service.IRegionService;
import com.dlz.boot.app.sys.system.vo.RegionVO;
import com.dlz.boot.base.util.bean.BeanUtil;
import com.dlz.db.DB;
import com.dlz.kit.exception.ValidateException;
import com.dlz.kit.util.StringUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 行政区划表 服务实现类
 *
 * @author dk
 */
@Service
@lombok.RequiredArgsConstructor
public class RegionServiceImpl implements IRegionService {
    private final JdbcTemplate jdbc;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean submit(Region region) {
        String parentCode = region.getParentCode();
        if (StringUtils.isBlank(parentCode)) {
            throw new ValidateException("父节点不能为空");
        }
        Region parent = "0".equals(parentCode) ? null : RegionCache.getByCode(parentCode);
        if (parent == null && !"0".equals(parentCode)) {
            throw new ValidateException("父节点不存在");
        }
        String code = region.getCode();
        boolean automatic = StringUtils.isBlank(code);
        if (automatic) {
            code = nextChildCode(parentCode);
            region.setCode(code);
        }
        if (code.equals(parentCode) || (parent != null && code.endsWith("00"))) {
            throw new ValidateException("子节点编号无效");
        }
        if (!automatic && DB.pojo.selectById(Region.class, code) != null) {
            boolean updated = DB.pojo.updateById(region) > 0;
            SysCacheEnums.REGION.clear();
            return updated;
        }
        if (parent == null) {
            region.setAncestors("0");
        } else {
            String ancestors = parent.getAncestors();
            region.setAncestors(StringUtils.isBlank(ancestors) || "0".equals(ancestors)
                    ? parentCode : ancestors + "," + parentCode);
        }
        Integer level = region.getRegionLevel();
        if (level == null) {
            throw new ValidateException("区划层级不能为空");
        }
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
        DB.pojo.insert(region);
        SysCacheEnums.REGION.clear();
        return true;
    }

    private String nextChildCode(String parentCode) {
        String previous = DB.pojo.selectWrapper(Region.class).select(Region::getCode)
                .eq(Region::getParentCode, parentCode).orderByDesc(Region::getCode)
                .page(1, 1).queryStr();
        if (previous == null) {
            return parentCode + "01";
        }
        if (previous.length() < 2 || !previous.matches("[0-9]+")) {
            throw new ValidateException("同级区划编码无法自动递增，请手工填写");
        }
        int suffix = Integer.parseInt(previous.substring(previous.length() - 2));
        if (suffix == 99) {
            throw new ValidateException("最大子编号为99，不能再添加新的子节点");
        }
        return previous.substring(0, previous.length() - 2) + String.format(Locale.ROOT, "%02d", suffix + 1);
    }

    @Override
    public boolean removeRegion(String id) {
        long cnt = DB.pojo.selectWrapper(Region.class).eq(Region::getParentCode, id).count();
        if (cnt > 0) {
            throw new ValidateException("请先删除子节点!");
        }
        boolean removed = DB.pojo.deleteByIds(Region.class, id) > 0;
        SysCacheEnums.REGION.clear();
        return removed;
    }

    @Override
    public List<RegionVO> lazyList(String parentCode, Map<String, Object> param) {
        return DB.sql.selectWrapper("key.region.lazyList")
                .addPara("parentCode", parentCode)
                .addParas(param)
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
    @Transactional(rollbackFor = Exception.class)
    public void importRegion(List<RegionExcel> data, Boolean isCovered) {
        if (data == null || data.isEmpty()) {
            return;
        }
        Set<String> codes = new HashSet<>();
        for (RegionExcel row : data) {
            if (StringUtils.isBlank(row.getCode()) || !codes.add(row.getCode())) {
                throw new ValidateException("区划编码不能为空或重复");
            }
        }
        // Excel 分批回调。只更新本批次出现的编码，保留未导入的区划。
        Set<String> existing = new HashSet<>();
        for (int from = 0; from < data.size(); from += 500) {
            List<String> part = data.subList(from, Math.min(data.size(), from + 500)).stream()
                    .map(RegionExcel::getCode).toList();
            // 按字符串绑定，保留 "01" 等编码的前导零。
            String placeholders = String.join(",", Collections.nCopies(part.size(), "?"));
            existing.addAll(jdbc.queryForList("select code from sys_region where code in (" + placeholders + ")",
                    String.class, part.toArray()));
        }
        if (!Boolean.TRUE.equals(isCovered) && !existing.isEmpty()) {
            throw new ValidateException("已存在相同区划编码，请确认是否覆盖");
        }
        for (RegionExcel row : data) {
            Region region = BeanUtil.copy(row, Region.class);
            if (existing.contains(row.getCode())) {
                DB.pojo.updateById(region);
            } else {
                DB.pojo.insert(region);
            }
        }
        SysCacheEnums.REGION.clear();
    }
}

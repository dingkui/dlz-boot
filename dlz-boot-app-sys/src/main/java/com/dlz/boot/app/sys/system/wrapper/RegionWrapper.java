package com.dlz.boot.app.sys.system.wrapper;

import com.dlz.boot.app.sys.system.cache.RegionCache;
import com.dlz.boot.app.sys.system.entity.Region;
import com.dlz.boot.app.sys.system.vo.RegionVO;
import com.dlz.boot.base.api.BaseEntityWrapper;
import com.dlz.boot.base.util.bean.BeanUtil;
import com.dlz.kit.util.tree.TreeUtil;

import java.util.List;
import java.util.Objects;

/**
 * 包装类,返回视图层所需的字段
 *
 * @author dk
 */
public class RegionWrapper extends BaseEntityWrapper<Region, RegionVO> {

	public static RegionWrapper build() {
		return new RegionWrapper();
	}

	@Override
	public RegionVO entityVO(Region region) {
		RegionVO regionVO = Objects.requireNonNull(BeanUtil.copy(region, RegionVO.class));
		Region parentRegion = RegionCache.getByCode(region.getParentCode());
		if(parentRegion != null){
			regionVO.setParentName(parentRegion.getName());
		}
		return regionVO;
	}

	public List<RegionVO> listNodeLazyVO(List<RegionVO> list) {
		return TreeUtil.toTree(list);
	}

}

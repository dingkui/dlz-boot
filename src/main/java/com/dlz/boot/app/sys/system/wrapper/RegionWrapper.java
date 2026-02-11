package com.dlz.boot.app.sys.system.wrapper;

import com.dlz.boot.app.comm.base.BaseEntityWrapper;
import com.dlz.boot.app.sys.system.cache.RegionCache;
import com.dlz.boot.app.sys.system.entity.Region;
import com.dlz.boot.app.sys.system.vo.RegionVO;
import com.dlz.boot.comm.utils.BeanUtil;
import com.dlz.comm.util.tree.TreeUtil;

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
		regionVO.setParentName(parentRegion.getName());
		return regionVO;
	}

	public List<RegionVO> listNodeLazyVO(List<RegionVO> list) {
		return TreeUtil.toTree(list);
	}

}

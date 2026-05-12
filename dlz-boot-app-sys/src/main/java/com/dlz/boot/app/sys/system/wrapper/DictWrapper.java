package com.dlz.boot.app.sys.system.wrapper;

import com.dlz.boot.app.comm.constant.Const;
import com.dlz.boot.app.sys.system.cache.DictCache;
import com.dlz.boot.app.sys.system.entity.Dict;
import com.dlz.boot.app.sys.system.vo.DictVO;
import com.dlz.boot.base.api.BaseEntityWrapper;
import com.dlz.boot.base.util.bean.BeanUtil;
import com.dlz.kit.util.tree.TreeUtil;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


/**
 * 包装类,返回视图层所需的字段
 *
 * @author dk
 */
public class DictWrapper extends BaseEntityWrapper<Dict, DictVO> {

	public static DictWrapper build() {
		return new DictWrapper();
	}

	@Override
	public DictVO entityVO(Dict dict) {
		DictVO dictVO = Objects.requireNonNull(BeanUtil.copy(dict, DictVO.class));
		if (Objects.equals(dict.getParentId(), Const.DlzConstant.TOP_PARENT_ID)) {
			dictVO.setParentName(Const.DlzConstant.TOP_PARENT_NAME);
		} else {
			Dict parent = DictCache.getById(dict.getParentId());
			dictVO.setParentName(parent.getDictValue());
		}
		return dictVO;
	}

	public List<DictVO> listNodeVO(List<Dict> list) {
		List<DictVO> collect = list.stream().map(dict -> BeanUtil.copy(dict, DictVO.class)).collect(Collectors.toList());
		return TreeUtil.toTree(collect);
	}

}

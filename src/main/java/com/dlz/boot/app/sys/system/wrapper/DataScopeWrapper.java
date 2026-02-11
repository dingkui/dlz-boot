package com.dlz.boot.app.sys.system.wrapper;

import com.dlz.boot.app.comm.base.BaseEntityWrapper;
import com.dlz.boot.app.sys.system.cache.DictCache;
import com.dlz.boot.app.sys.system.entity.DataScope;
import com.dlz.boot.app.sys.system.vo.DataScopeVO;
import com.dlz.boot.comm.utils.BeanUtil;

import java.util.Objects;


/**
 * 包装类,返回视图层所需的字段
 *
 * @author dk
 */
public class DataScopeWrapper extends BaseEntityWrapper<DataScope, DataScopeVO> {

	public static DataScopeWrapper build() {
		return new DataScopeWrapper();
	}

	@Override
	public DataScopeVO entityVO(DataScope dataScope) {
		DataScopeVO dataScopeVO = Objects.requireNonNull(BeanUtil.copy(dataScope, DataScopeVO.class));
		String scopeTypeName = DictCache.DATA_SCOPE_TYPE.getValue(dataScope.getScopeType());
		dataScopeVO.setScopeTypeName(scopeTypeName);
		return dataScopeVO;
	}

}

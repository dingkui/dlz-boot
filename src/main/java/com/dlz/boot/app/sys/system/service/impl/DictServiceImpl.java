package com.dlz.boot.app.sys.system.service.impl;

import com.dlz.boot.app.sys.system.cache.DictCache;
import com.dlz.boot.app.sys.system.cache.SysCacheEnums;
import com.dlz.boot.app.sys.system.entity.Dict;
import com.dlz.boot.app.sys.system.service.IDictService;
import com.dlz.boot.app.sys.system.vo.DictVO;
import com.dlz.boot.comm.constant.Const;
import com.dlz.comm.exception.ValidateException;
import com.dlz.comm.util.StringUtils;
import com.dlz.comm.util.tree.TreeUtil;
import com.dlz.framework.db.holder.DBHolder;
import com.dlz.framework.db.modal.DB;
import com.dlz.framework.db.modal.para.SqlKeyQuery;
import com.dlz.framework.db.modal.para.WrapperQuery;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 服务实现类
 *
 * @author dk
 */
@Service
public class DictServiceImpl implements IDictService {


	@Override
	public List<DictVO> tree() {
		final SqlKeyQuery para = DB.sqlSelect(" select id, parent_id, dict_value as title, id as value, id as \"key\" from sys_dict where is_deleted = 0");
		return TreeUtil.toTree(DBHolder.getService().getBeanList(para,DictVO.class));
	}

	@Override
	public List<DictVO> parentTree() {
		final SqlKeyQuery para = DB.sqlSelect("select id, parent_id, dict_value as title, id as value, id as \"key\" from sys_dict where is_deleted = 0 and parent_id = 0");
		return TreeUtil.toTree(DBHolder.getService().getBeanList(para,DictVO.class));
	}


	@Override
	public boolean submit(Dict dict) {
		final WrapperQuery<Dict> eq = DB.query(Dict.class).eq(Dict::getCode, dict.getCode()).eq(Dict::getDictKey, dict.getDictKey());
		if(StringUtils.isNotEmpty(dict.getId())){
			eq.ne(Dict::getId, dict.getId());
		}
		int cnt = eq.count();
		if (cnt > 0) {
			throw new ValidateException("当前字典键值已存在!");
		}
		// 修改顶级字典后同步更新下属字典的编号
		if (StringUtils.isNotEmpty(dict.getId()) && dict.getParentId().longValue() == Const.DlzConstant.TOP_PARENT_ID) {
			Dict parent = DictCache.getById(dict.getId());
			DB.update(Dict.class)
					.set(Dict::getCode, dict.getCode())
					.eq(Dict::getCode, parent.getCode())
					.ne(Dict::getParentId, Const.DlzConstant.TOP_PARENT_ID).excute();
		}
		if (StringUtils.isEmpty(dict.getParentId())) {
			dict.setParentId(Const.DlzConstant.TOP_PARENT_ID);
		}
		dict.setIsDeleted(Const.DlzConstant.DB_NOT_DELETED);
		SysCacheEnums.DICT.clear();
		return DB.insertOrUpdate(dict)>0;
	}

	@Override
	public boolean removeDict(String ids) {
		int cnt = DB.query(Dict.class).in(Dict::getParentId, ids).count();
		if (cnt > 0) {
			throw new ValidateException("请先删除子节点!");
		}
		return DB.removeByIds(Dict.class,ids)>0;
	}

}

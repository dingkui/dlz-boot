package com.dlz.boot.app.sys.system.service.impl;

import com.dlz.boot.app.sys.system.cache.DictBizCache;
import com.dlz.boot.app.sys.system.cache.SysCacheEnums;
import com.dlz.boot.app.sys.system.entity.DictBiz;
import com.dlz.boot.app.sys.system.service.IDictBizService;
import com.dlz.boot.app.sys.system.vo.DictBizVO;
import com.dlz.boot.comm.constant.Const;
import com.dlz.comm.exception.ValidateException;
import com.dlz.comm.util.StringUtils;
import com.dlz.comm.util.tree.TreeComm;
import com.dlz.comm.util.tree.TreeUtil;
import com.dlz.framework.db.modal.DB;
import com.dlz.framework.db.modal.para.WrapperQuery;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 服务实现类
 *
 * @author dk
 */
@Service
public class DictBizServiceImpl implements IDictBizService {

	@Override
	public List<TreeComm> tree() {
		return TreeUtil.toTree(DB.sqlSelect("key.dict.tree").queryList(TreeComm.class));
	}

	@Override
	public List<TreeComm> parentTree() {
		return TreeUtil.toTree(DB.sqlSelect("key.dict.parentTree").queryList(TreeComm.class));
	}

	@Override
	public boolean submit(DictBiz dict) {
		final WrapperQuery<DictBiz> lqw = DB.query(DictBiz.class).eq(DictBiz::getCode, dict.getCode())
				.eq(DictBiz::getDictKey, dict.getDictKey());
		if(StringUtils.isNotEmpty(dict.getId())){
			lqw.ne(DictBiz::getId, dict.getId());
		}
		int cnt = lqw.count();
		if (cnt > 0) {
			throw new ValidateException("当前字典键值已存在!");
		}
		// 修改顶级字典后同步更新下属字典的编号
		if (StringUtils.isNotEmpty(dict.getId()) && dict.getParentId().longValue() == Const.DlzConstant.TOP_PARENT_ID) {
			DictBiz parent = DictBizCache.getById(dict.getId());
			DB.update(DictBiz.class)
					.set(DictBiz::getCode, dict.getCode())
					.eq(DictBiz::getCode, parent.getCode())
					.ne(DictBiz::getParentId, Const.DlzConstant.TOP_PARENT_ID)
					.excute();
		}
		if (StringUtils.isEmpty(dict.getParentId())) {
			dict.setParentId(Const.DlzConstant.TOP_PARENT_ID);
		}
		dict.setIsDeleted(Const.DlzConstant.DB_NOT_DELETED);
		SysCacheEnums.DICT_BIZ.clear();
		if(StringUtils.isNotEmpty(dict.getId())){
			return DB.updateById(dict)>0;
		}else{
			return DB.insert(dict).excute()>0;
		}
	}

	@Override
	public boolean removeDict(String ids) {
		final WrapperQuery<DictBiz> lqw = DB.query(DictBiz.class).in(DictBiz::getParentId, ids)
				.eq(DictBiz::getIsDeleted, 0);
		int cnt = lqw.count();
		if (cnt > 0) {
			throw new ValidateException("请先删除子节点!");
		}
		return DB.update(DictBiz.class).set(DictBiz::getIsDeleted, 1).in(DictBiz::getId, ids).excute()>0;
	}

}

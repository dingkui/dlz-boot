package com.dlz.boot.app.sys.system.service.impl;

import com.dlz.boot.app.comm.constant.Const;
import com.dlz.boot.app.sys.system.cache.DictBizCache;
import com.dlz.boot.app.sys.system.cache.SysCacheEnums;
import com.dlz.boot.app.sys.system.entity.DictBiz;
import com.dlz.boot.app.sys.system.service.IDictBizService;
import com.dlz.db.modal.DB;
import com.dlz.db.modal.wrapper.PojoQuery;
import com.dlz.kit.exception.ValidateException;
import com.dlz.kit.util.StringUtils;
import com.dlz.kit.util.tree.TreeComm;
import com.dlz.kit.util.tree.TreeUtil;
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
		return TreeUtil.toTree(DB.sql.selectWrapper("key.dict.tree").list(TreeComm.class));
	}

	@Override
	public List<TreeComm> parentTree() {
		return TreeUtil.toTree(DB.sql.selectWrapper("key.dict.parentTree").list(TreeComm.class));
	}

	@Override
	public boolean submit(DictBiz dict) {
		final PojoQuery<DictBiz> lqw = DB.pojo.selectWrapper(DictBiz.class).eq(DictBiz::getCode, dict.getCode())
				.eq(DictBiz::getDictKey, dict.getDictKey());
		if(StringUtils.isNotEmpty(dict.getId())){
			lqw.ne(DictBiz::getId, dict.getId());
		}
        long cnt = lqw.count();
		if (cnt > 0) {
			throw new ValidateException("当前字典键值已存在!");
		}
		// 修改顶级字典后同步更新下属字典的编号
		if (StringUtils.isNotEmpty(dict.getId()) && dict.getParentId().longValue() == Const.DlzConstant.TOP_PARENT_ID) {
			DictBiz parent = DictBizCache.getById(dict.getId());
			DB.pojo.updateWrapper(DictBiz.class)
					.set(DictBiz::getCode, dict.getCode())
					.eq(DictBiz::getCode, parent.getCode())
					.ne(DictBiz::getParentId, Const.DlzConstant.TOP_PARENT_ID)
					.execute();
		}
		if (StringUtils.isEmpty(dict.getParentId())) {
			dict.setParentId(Const.DlzConstant.TOP_PARENT_ID);
		}
		dict.setDeleted(Const.DlzConstant.DB_NOT_DELETED);
		SysCacheEnums.DICT_BIZ.clear();
		if(StringUtils.isNotEmpty(dict.getId())){
			return DB.pojo.updateById(dict)!=null;
		}else{
			return DB.pojo.insert(dict)!=null;
		}
	}

	@Override
	public boolean removeDict(String ids) {
		final PojoQuery<DictBiz> lqw = DB.pojo.selectWrapper(DictBiz.class).in(DictBiz::getParentId, ids)
				.eq(DictBiz::getDeleted, 0);
        long cnt = lqw.count();
		if (cnt > 0) {
			throw new ValidateException("请先删除子节点!");
		}
		return DB.pojo.updateWrapper(DictBiz.class).set(DictBiz::getDeleted, 1).in(DictBiz::getId, ids).execute()>0;
	}

}

package com.dlz.boot.app.sys.system.service.impl;

import com.dlz.boot.app.comm.constant.Const;
import com.dlz.boot.app.sys.system.cache.DictCache;
import com.dlz.boot.app.sys.system.cache.SysCacheEnums;
import com.dlz.boot.app.sys.system.entity.Dict;
import com.dlz.boot.app.sys.system.service.IDictService;
import com.dlz.boot.app.sys.system.vo.DictVO;
import com.dlz.db.modal.DB;
import com.dlz.db.modal.wrapper.PojoQuery;
import com.dlz.kit.exception.ValidateException;
import com.dlz.kit.util.StringUtils;
import com.dlz.kit.util.tree.TreeUtil;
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
        final String sql = "select id, parent_id, dict_value as title, id as value, id as \"key\" from sys_dict where deleted = 0";
        return TreeUtil.toTree(DB.sql.selectWrapper(sql).list(DictVO.class));
    }

    @Override
    public List<DictVO> parentTree() {
        final String sql = "select id, parent_id, dict_value as title, id as value, id as \"key\" from sys_dict where deleted = 0 and parent_id = 0";
        return TreeUtil.toTree(DB.sql.selectWrapper(sql).list(DictVO.class));
    }


    @Override
    public boolean submit(Dict dict) {
        final PojoQuery<Dict> eq = DB.pojo.selectWrapper(Dict.class).eq(Dict::getCode, dict.getCode()).eq(Dict::getDictKey, dict.getDictKey());
        if (StringUtils.isNotEmpty(dict.getId())) {
            eq.ne(Dict::getId, dict.getId());
        }
        long cnt = eq.count();
        if (cnt > 0) {
            throw new ValidateException("当前字典键值已存在!");
        }
        // 修改顶级字典后同步更新下属字典的编号
        if (StringUtils.isNotEmpty(dict.getId()) && dict.getParentId().longValue() == Const.DlzConstant.TOP_PARENT_ID) {
            Dict parent = DictCache.getById(dict.getId());
            DB.pojo.updateWrapper(Dict.class)
                    .set(Dict::getCode, dict.getCode())
                    .eq(Dict::getCode, parent.getCode())
                    .ne(Dict::getParentId, Const.DlzConstant.TOP_PARENT_ID).execute();
        }
        if (StringUtils.isEmpty(dict.getParentId())) {
            dict.setParentId(Const.DlzConstant.TOP_PARENT_ID);
        }
        dict.setDeleted(Const.DlzConstant.DB_NOT_DELETED);
        SysCacheEnums.DICT.clear();
        DB.pojo.save(dict);
        return true;
    }

    @Override
    public boolean removeDict(String ids) {
        long cnt = DB.pojo.selectWrapper(Dict.class).in(Dict::getParentId, ids).count();
        if (cnt > 0) {
            throw new ValidateException("请先删除子节点!");
        }
        return DB.pojo.deleteByIds(Dict.class, ids) > 0;
    }

}

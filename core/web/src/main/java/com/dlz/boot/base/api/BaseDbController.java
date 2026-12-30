package com.dlz.boot.base.api;

import com.dlz.db.DB;
import com.dlz.db.model.Page;
import com.dlz.db.model.ResultMap;
import com.dlz.db.wrapper.PojoQuery;
import com.dlz.db.wrapper.SqlQuery;

import java.util.Map;

/**
 * Dlz控制器封装类
 *
 * @author dk
 */
public class BaseDbController extends BaseController {
    protected <T> Page<T> queryPage(PojoQuery<T> queryWrapper) {
        return queryWrapper.queryBeanPage();
    }
    protected <T> Page<T> queryPage(PojoQuery<T> queryWrapper, Query query) {
        return queryWrapper.page(query.toPage()).queryBeanPage();
    }
    protected <T> T insertOrUpdate(T obj) {
        return DB.pojo.save(obj);
    }

    protected <T> T updateById(T obj) {
        DB.pojo.updateById(obj);
        return obj;
    }

    protected SqlQuery mkQueryMap(String sqlKey, Query query) {
        return DB.sql.selectWrapper(sqlKey).page(query.toPage());
    }

    protected <T> PojoQuery<T> mkQuery(Class<T> tClass, Query query, Map<String, Object> para) {
        final PojoQuery<T> query1 = DB.pojo.selectWrapper(tClass);
        if (para != null) {
            query1.auto(para);
        }
        if (query != null) {
            query1.page(query.toPage());
        }
        return query1;
    }

    protected <T> Page<T> queryPage(Class<T> tClass, Query query, Map<String, Object> para) {
        return mkQuery(tClass, query, para).queryBeanPage();
    }

    protected <T> PojoQuery<T> mkQuery(T t, Query query) {
        return DB.pojo.selectWrapper((Class<T>)t.getClass()).auto(t).page(query.toPage());
    }

    protected <T> Page<T> queryPage(T t, Query query) {
        return DB.pojo.selectWrapper((Class<T>)t.getClass()).auto(t).page(query.toPage()).queryBeanPage();
    }

    protected Page<ResultMap> getPage(Page<ResultMap> page) {
        return page;
    }
}

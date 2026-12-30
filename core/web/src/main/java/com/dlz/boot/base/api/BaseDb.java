package com.dlz.boot.base.api;

import com.dlz.db.DB;
import com.dlz.db.wrapper.PojoQuery;
import com.dlz.kit.exception.SystemException;
import org.springframework.beans.BeanUtils;

import java.io.Serializable;
import java.util.function.Consumer;

/**
 * 数据库bean实现类
 *
 * @author dingkui
 */
public abstract class BaseDb<ME extends BaseDb> implements Serializable {
    public abstract Long getId();
    public abstract void setId(Long id);
    public void read(){
        Long id = getId();
        if(id==null){
            throw new SystemException("id不能为空");
        }
        final BaseDb me = DB.pojo.selectWrapper((Class<ME>)getClass()).eq("id", id).queryBean();
        if(me==null){
            throw new SystemException("id不存在");
        }
        BeanUtils.copyProperties(me, this);
    }
    public ME update(){
        Long id = getId();
        if(id==null){
            throw new SystemException("id不能为空");
        }
        DB.pojo.updateById(this);
        return (ME)this;
    }
    public ME insertOrUpdate(){
        return (ME)DB.pojo.save(this);
    }
    public ME insert(){
        return (ME)DB.pojo.insert(this);
    }

    public ME selectOne(Consumer<PojoQuery<ME>> ors){
        final PojoQuery<ME> query = DB.pojo.selectWrapper((Class<ME>)this.getClass());
        ors.accept(query);
        return query.queryBean();
    }
}

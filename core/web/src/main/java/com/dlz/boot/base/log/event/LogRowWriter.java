package com.dlz.boot.base.log.event;

import com.dlz.boot.base.log.model.LogAbstract;
import com.dlz.db.DB;
import com.dlz.db.core.anno.IdType;
import org.springframework.beans.BeanUtils;

/** 日志表使用非自增的 bigint 主键。只为落库副本填充 ID，事件仍可交给其他监听器。 */
final class LogRowWriter {
    private LogRowWriter() {}

    static void insert(Object source, LogAbstract row) {
        BeanUtils.copyProperties(source, row);
        if (row.getId() == null) {
            row.setId(Long.valueOf(IdType.ASSIGN_ID.mkId()));
        }
        DB.pojo.insert(row);
    }
}

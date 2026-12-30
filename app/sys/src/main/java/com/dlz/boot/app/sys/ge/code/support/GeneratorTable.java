package com.dlz.boot.app.sys.ge.code.support;

import lombok.Value;

import java.util.List;

/** 模板使用的表结构。数据库原名和 Java 名称分开，避免依赖 ORM 的内部元数据类型。 */
@Value
public class GeneratorTable {
    String name;
    String comment;
    String entityName;
    List<Column> columns;

    public Column getPrimaryKey() {
        return columns.stream().filter(Column::isPrimaryKey).findFirst()
                .orElseThrow(() -> new IllegalStateException("表 " + name + " 缺少主键"));
    }

    @Value
    public static class Column {
        String name;
        String propertyName;
        String javaType;
        String comment;
        boolean primaryKey;
        boolean autoIncrement;
        boolean nullable;
    }
}

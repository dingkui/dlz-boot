package com.dlz.example.app.demo.crud;

import com.dlz.db.core.anno.IdType;
import com.dlz.db.core.anno.TableId;
import com.dlz.db.core.anno.TableName;
import lombok.Data;

@Data
@TableName("demo_crud_region")
public class DemoRegion {
    @TableId(type = IdType.INPUT)
    private String code;
    private String parentCode;
    private String name;
}

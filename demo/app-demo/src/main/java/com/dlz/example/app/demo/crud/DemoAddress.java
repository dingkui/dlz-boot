package com.dlz.example.app.demo.crud;

import com.dlz.db.core.anno.IdType;
import com.dlz.db.core.anno.TableId;
import com.dlz.db.core.anno.TableName;
import lombok.Data;

@Data
@TableName("demo_crud_address")
public class DemoAddress {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String provinceCode;
    private String cityCode;
    private String districtCode;
    private String street;
}

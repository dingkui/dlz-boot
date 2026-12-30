package com.dlz.example.app.demo.entity;

import com.dlz.db.core.anno.IdType;
import com.dlz.db.core.anno.TableId;
import com.dlz.db.core.anno.TableName;
import lombok.Data;

@Data
@TableName("demo_task")
public class DemoTask {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private Integer done;
}

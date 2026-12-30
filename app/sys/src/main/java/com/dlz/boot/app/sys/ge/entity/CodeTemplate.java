package com.dlz.boot.app.sys.ge.entity;

import com.dlz.db.core.anno.IdType;
import com.dlz.db.core.anno.TableId;
import com.dlz.db.core.anno.TableName;
import lombok.Data;

/** 固定模板标识来自生成器，不能作为自定义文件名或输出路径。 */
@Data
@TableName("sys_code_template")
public class CodeTemplate {
    @TableId(value = "template_key", type = IdType.INPUT)
    private String templateKey;
    private String name;
    private String content;
    private Integer enabled;
}

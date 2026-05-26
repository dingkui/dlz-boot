package com.dlz.boot.app.demo.model;

import com.dlz.db.annotation.IdType;
import com.dlz.db.annotation.TableId;
import com.dlz.db.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("user")
public class User {
    @TableId(type=IdType.AUTO)
    private Long id;
    private String name;
    private Integer age;
    private Date createTime;
    private String sex;
    private String flag;
    private String score;
    private String deptId;
    private String isDeleted;

}

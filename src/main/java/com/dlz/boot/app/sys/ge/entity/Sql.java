package com.dlz.boot.app.sys.ge.entity;

import com.dlz.framework.db.annotation.IdType;
import com.dlz.framework.db.annotation.TableId;
import com.dlz.framework.db.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * sql配置表实体类
 *
 * @author dk
 * @since 2023-12-11
 */
@Data
@TableName("sys_sql")
@ApiModel(value = "Sql对象", description = "sql配置表")
public class Sql implements Serializable {
	private static final long serialVersionUID = 1L;
	/** id */
    @ApiModelProperty(value = "id")
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;
	/** key */
    @ApiModelProperty(value = "key")
	private String sqlKey;
	/** sql */
    @ApiModelProperty(value = "sql")
	private String sqlValue;
	/** sql执行角色 */
    @ApiModelProperty(value = "sql执行角色")
	private String sqlRole;
	/** 名称 */
    @ApiModelProperty(value = "名称")
	private String name;
	/** 创建日期 默认为当前时间 */
    @ApiModelProperty(value = "创建日期 默认为当前时间")
	private LocalDateTime createDate;
	/** 更新日期 默认为当前时间 */
    @ApiModelProperty(value = "更新日期 默认为当前时间")
	private LocalDateTime updateDate;
	/** 创建人编号 当前用户ID */
    @ApiModelProperty(value = "创建人编号 当前用户ID")
	private String creatorId;
	/** 更新人编号 当前用户ID */
    @ApiModelProperty(value = "更新人编号 当前用户ID")
	private String updaterId;
}

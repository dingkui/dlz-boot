package com.dlz.boot.app.sys.system.entity;

import com.dlz.framework.db.annotation.IdType;
import com.dlz.framework.db.annotation.TableId;
import com.dlz.framework.db.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户登录记录表实体类
 *
 * @author dk
 * @since 2024-02-26
 */
@Data
@TableName("SYS_LOGIN_LOG")
@ApiModel(value = "LoginLog对象", description = "用户登录记录表")
public class LoginLog implements Serializable {

	private static final long serialVersionUID = 1L;

	/** ID */
    @ApiModelProperty(value = "ID")
	@TableId(type= IdType.AUTO)
	private Long id;
	/** 用户id */
    @ApiModelProperty(value = "用户id")
	private Long userId;
	/** 用户名 */
    @ApiModelProperty(value = "用户名")
	private String userName;
	/** 最后登录时间 */
    @ApiModelProperty(value = "最后登录时间")
	private Date lastLoginTime;
	/** 是否在线 */
    @ApiModelProperty(value = "是否在线")
	private String online;


}

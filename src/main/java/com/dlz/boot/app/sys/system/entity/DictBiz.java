package com.dlz.boot.app.sys.system.entity;

import com.dlz.framework.db.annotation.TableName;
import io.swagger.annotations.ApiModel;
import lombok.Data;

/**
 * 实体类
 *
 * @author dk
 */
@Data
@TableName("sys_dict_biz")
@ApiModel(value = "DictBiz对象", description = "DictBiz对象")
public class DictBiz extends Dict {
	private static final long serialVersionUID = 1L;
}

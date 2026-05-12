package com.dlz.boot.app.develop.vo;

import com.dlz.boot.app.develop.entity.Sql;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * sql配置表视图实体类
 *
 * @author dk
 * @since 2023-12-11
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "SqlVO对象", description = "sql配置表")
public class SqlVO extends Sql {
	private static final long serialVersionUID = 1L;

}

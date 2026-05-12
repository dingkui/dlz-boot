package com.dlz.boot.app.develop.dto;

import com.dlz.boot.app.develop.entity.Sql;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * sql配置表数据传输对象实体类
 *
 * @author dk
 * @since 2023-12-11
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SqlDTO extends Sql {
	private static final long serialVersionUID = 1L;

}

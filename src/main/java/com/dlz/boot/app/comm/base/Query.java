package com.dlz.boot.app.comm.base;

import com.dlz.comm.util.StringUtils;
import com.dlz.comm.util.ValUtil;
import com.dlz.framework.db.modal.result.Order;
import com.dlz.framework.db.modal.result.Page;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 分页工具
 *
 * @author dk
 */
@Data
@Accessors(chain = true)
@ApiModel(description = "查询条件")
public class Query {

	/**
	 * 当前页
	 */
	@ApiModelProperty(value = "当前页")
	private Integer current=1;

	/**
	 * 每页的数量
	 */
	@ApiModelProperty(value = "每页的数量")
	private Integer size=20;

	/**
	 * 正排序规则
	 */
	@ApiModelProperty(hidden = true)
	private String ascs;

	/**
	 * 倒排序规则
	 */
	@ApiModelProperty(hidden = true)
	private String descs;

	public <T> Page<T> toPage() {
		Page<T> page = new Page<>(ValUtil.toInt(current, 1), ValUtil.toInt(size, 20));
		if(!StringUtils.isEmpty(ascs)){
			page.addOrder(Order.ascs(this.ascs.split(",")));
		}
		if(!StringUtils.isEmpty(descs)){
			page.addOrder(Order.descs(this.descs.split(",")));
		}
		return page;
	}
}

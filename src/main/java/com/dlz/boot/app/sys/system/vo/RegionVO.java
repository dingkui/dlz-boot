package com.dlz.boot.app.sys.system.vo;

import com.dlz.boot.app.sys.system.entity.Region;
import com.dlz.comm.util.ValUtil;
import com.dlz.comm.util.tree.ITree;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

/**
 * 行政区划表视图实体类
 *
 * @author dk
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "RegionVO对象", description = "行政区划表")
public class RegionVO extends Region implements ITree<Long,RegionVO> {
	private static final long serialVersionUID = 1L;
	/**
	 * 父节点名称
	 */
	private String parentName;

	/**
	 * 是否有子孙节点
	 */
	@JsonInclude(JsonInclude.Include.NON_EMPTY)
	private Boolean hasChildren;

	/**
	 * 子孙节点
	 */
	@JsonInclude(JsonInclude.Include.NON_EMPTY)
	private List<RegionVO> children;
	@Override
	public Long getId() {
		return ValUtil.toLongZero(this.getCode());
	}

	@Override
	public Long getParentId() {
		return ValUtil.toLongZero(this.getParentCode());
	}

	@Override
	public List<RegionVO> getChildren() {
		if (this.children == null) {
			this.children = new ArrayList<>();
		}
		return this.children;
	}
}

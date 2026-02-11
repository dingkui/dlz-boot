package com.dlz.boot.app.comm.base;

import com.dlz.framework.db.modal.result.Page;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 视图包装基类
 *
 * @author dk
 */
public abstract class BaseEntityWrapper<E, V> {

	/**
	 * 单个实体类包装
	 *
	 * @param entity 实体类
	 * @return V
	 */
	public abstract V entityVO(E entity);

	/**
	 * 实体类集合包装
	 *
	 * @param list 实体类集合
	 * @return List<V>
	 */
	public List<V> listVO(List<E> list) {
		return list.stream().map(this::entityVO).collect(Collectors.toList());
	}

	/**
	 * 分页实体类集合包装
	 *
	 * @param pages 分页对象
	 * @return Page<V>
	 */
	public Page<V> pageVO(Page<E> pages) {
		List<V> records = listVO(pages.getRecords());
		Page<V> pageVo = Page.build(pages.getCurrent(), pages.getSize());
		pageVo.setTotal(pages.getTotal());
		pageVo.setRecords(records);
		return pageVo;
	}

	/**
	 * 分页实体类集合包装
	 *
	 * @param pages 分页对象
	 * @return Page<V>
	 */
	public Page<V> toVo(Page<E> pages) {
		Page<V> pageVo = Page.build(pages.getCurrent(), pages.getSize());
		return pageVo.setTotal(pages.getTotal()).setRecords(listVO(pages.getRecords()));
	}

}

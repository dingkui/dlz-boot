package com.dlz.boot.app.sys.system.service;

import com.dlz.boot.app.sys.system.entity.Dict;
import com.dlz.boot.app.sys.system.vo.DictVO;

import java.util.List;

/**
 * 服务类
 *
 * @author dk
 */
public interface IDictService{

	/**
	 * 树形结构
	 *
	 * @return
	 */
	List<DictVO> tree();

	/**
	 * 树形结构
	 *
	 * @return
	 */
	List<DictVO> parentTree();

	/**
	 * 新增或修改
	 *
	 * @param dict
	 * @return
	 */
	boolean submit(Dict dict);

	/**
	 * 删除字典
	 *
	 * @param ids
	 * @return
	 */
	boolean removeDict(String ids);


}

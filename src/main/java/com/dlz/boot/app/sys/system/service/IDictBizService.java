package com.dlz.boot.app.sys.system.service;

import com.dlz.boot.app.sys.system.entity.DictBiz;
import com.dlz.boot.app.sys.system.vo.DictBizVO;
import com.dlz.comm.util.tree.TreeComm;

import java.util.List;

/**
 * 服务类
 *
 * @author dk
 */
public interface IDictBizService {

	/**
	 * 树形结构
	 *
	 * @return
	 */
	List<TreeComm> tree();

	/**
	 * 树形结构
	 *
	 * @return
	 */
	List<TreeComm> parentTree();



	/**
	 * 新增或修改
	 *
	 * @param dict
	 * @return
	 */
	boolean submit(DictBiz dict);

	/**
	 * 删除字典
	 *
	 * @param ids
	 * @return
	 */
	boolean removeDict(String ids);


}

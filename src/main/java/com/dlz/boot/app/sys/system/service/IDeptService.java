package com.dlz.boot.app.sys.system.service;

import com.dlz.boot.app.sys.system.entity.Dept;
import com.dlz.boot.app.sys.system.vo.DeptVO;
import com.dlz.comm.util.tree.TreeComm;

import java.util.List;
import java.util.Map;

/**
 * 服务类
 *
 * @author dk
 */
public interface IDeptService{

	/**
	 * 懒加载部门列表
	 *
	 * @param parentId
	 * @param param
	 * @return
	 */
	List<DeptVO> lazyList(Long parentId, Map<String, Object> param);

	/**
	 * 树形结构
	 *
	 * @return
	 */
	List<TreeComm> tree();

	/**
	 * 懒加载树形结构
	 *
	 * @param parentId
	 * @return
	 */
	List<TreeComm> lazyTree(Long parentId);

	/**
	 * 获取部门ID
	 *
	 * @param deptNames
	 * @return
	 */
	String getDeptIds(String deptNames);

	/**
	 * 获取部门ID
	 *
	 * @param deptNames
	 * @return
	 */
	String getDeptIdsByFuzzy(String deptNames);

	/**
	 * 获取部门名
	 *
	 * @param deptIds
	 * @return
	 */
	List<String> getDeptNames(String deptIds);

	/**
	 * 获取子部门ID
	 *
	 * @param deptId
	 * @return
	 */
	List<Dept> getDeptChild(Long deptId);

	/**
	 * 删除部门
	 *
	 * @param ids
	 * @return
	 */
	boolean removeDept(String ids);

	/**
	 * 提交
	 *
	 * @param dept
	 * @return
	 */
	boolean submit(Dept dept);

	/**
	 * 部门信息查询
	 *
	 * @param deptName
	 * @param parentId
	 * @return
	 */
	List<DeptVO> search(String deptName, Long parentId);

}

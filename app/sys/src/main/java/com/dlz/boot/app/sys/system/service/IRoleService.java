package com.dlz.boot.app.sys.system.service;

import com.dlz.boot.app.sys.system.entity.Role;
import com.dlz.boot.app.sys.system.vo.RoleVO;
import com.dlz.kit.util.tree.TreeComm;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 服务类
 *
 * @author dk
 */
public interface IRoleService {


	/**
	 * 树形结构
	 *
	 * @return
	 */
	List<TreeComm> tree();

	/**
	 * 权限配置
	 *
	 * @param roleIds      角色id集合
	 * @param menuIds      菜单id集合
	 * @param dataScopeIds 数据权限id集合
	 * @param apiScopeIds  接口权限id集合
	 * @return 是否成功
	 */
	boolean grant(@NotEmpty List<Long> roleIds, List<Long> menuIds, List<Long> dataScopeIds, List<Long> apiScopeIds);



	/**
	 * 提交
	 *
	 * @param role
	 * @return
	 */
	boolean submit(Role role);

	/**
	 * 角色信息查询
	 *
	 * @param roleName
	 * @param parentId
	 * @return
	 */
	List<RoleVO> search(String roleName, Long parentId);

	/**
	 * 删除角色
	 *
	 * @param ids
	 * @return
	 */
	boolean removeRole(String ids);


}

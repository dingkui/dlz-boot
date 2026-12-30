package com.dlz.boot.app.sys.system.wrapper;

import com.dlz.boot.app.sys.system.cache.DictCache;
import com.dlz.boot.app.sys.system.cache.SysCache;
import com.dlz.boot.app.sys.system.entity.User;
import com.dlz.boot.app.sys.system.vo.UserVO;
import com.dlz.boot.base.api.BaseEntityWrapper;
import com.dlz.boot.base.util.bean.BeanUtil;
import com.dlz.boot.base.util.function.Func;

import java.util.List;
import java.util.Objects;

/**
 * 包装类,返回视图层所需的字段
 *
 * @author dk
 */
public class UserWrapper extends BaseEntityWrapper<User, UserVO> {

	public static UserWrapper build() {
		return new UserWrapper();
	}

	@Override
	public UserVO entityVO(User user) {
		UserVO userVO = Objects.requireNonNull(BeanUtil.copy(user, UserVO.class));
		List<String> roleName = user.getRoleId() == null || user.getRoleId().isBlank() ? List.of() : SysCache.getRoleNames(user.getRoleId());
		List<String> deptName = user.getDeptId() == null || user.getDeptId().isBlank() ? List.of() : SysCache.getDeptNames(user.getDeptId());
		List<String> postName = user.getPostId() == null || user.getPostId().isBlank() ? List.of() : SysCache.getPostNames(user.getPostId());
		userVO.setRoleName(Func.join(roleName));
		userVO.setDeptName(Func.join(deptName));
		userVO.setPostName(Func.join(postName));
		userVO.setSexName(user.getSex() == null ? null : DictCache.SEX.getValue(user.getSex()));
		userVO.setUserTypeName(user.getUserType() == null ? null : DictCache.USER_TYPE.getValue(user.getUserType()));
		return userVO;
	}

}

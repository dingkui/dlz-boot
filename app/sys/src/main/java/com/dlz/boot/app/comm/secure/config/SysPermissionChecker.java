package com.dlz.boot.app.comm.secure.config;

import com.dlz.boot.base.auth.PermissionChecker;
import com.dlz.boot.base.auth.RoleProvider;
import com.dlz.boot.base.auth.model.TokenUser;
import com.dlz.boot.base.auth.constant.RoleConstant;
import com.dlz.boot.app.sys.system.cache.SysCache;
import org.springframework.util.StringUtils;
import lombok.RequiredArgsConstructor;

/** 系统管理员继承所有权限，其他账号按系统菜单权限码校验。 */
@RequiredArgsConstructor
public class SysPermissionChecker implements PermissionChecker {
    private final RoleProvider roles;

    @Override
    public boolean hasPermission(TokenUser user, String permission) {
        return user != null && (roles.hasRole(user, RoleConstant.ADMINISTRATOR)
                || (StringUtils.hasText(user.getRoleId())
                && Boolean.TRUE.equals(SysCache.hasPermissionCode(permission, user.getRoleId()))));
    }
}

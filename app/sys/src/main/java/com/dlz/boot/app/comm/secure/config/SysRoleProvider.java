package com.dlz.boot.app.comm.secure.config;

import com.dlz.boot.base.auth.RoleProvider;
import com.dlz.boot.base.auth.constant.RoleConstant;
import com.dlz.boot.base.auth.model.TokenUser;
import com.dlz.boot.app.sys.system.cache.SysCache;
import java.util.List;
import org.springframework.util.StringUtils;

public class SysRoleProvider implements RoleProvider {
    @Override
    public List<String> roles(TokenUser user) {
        if (user == null) {
            return List.of();
        }
        List<String> aliases = StringUtils.hasText(user.getRoleId())
                ? SysCache.getRoleAlias(user.getRoleId()) : user.getRoles();
        return aliases == null ? List.of() : aliases;
    }

    @Override
    public boolean hasRole(TokenUser user, String role) {
        List<String> aliases = roles(user);
        return aliases.contains(RoleConstant.ADMINISTRATOR) || aliases.contains(role);
    }
}

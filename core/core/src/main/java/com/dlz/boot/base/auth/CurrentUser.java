package com.dlz.boot.base.auth;

import com.dlz.boot.base.api.ResultCode;
import com.dlz.boot.base.auth.exception.SecureException;
import com.dlz.boot.base.auth.model.TokenUser;

import java.util.Optional;
import java.util.function.Supplier;

/** 业务服务按需读取当前身份。只保存获取方式，不保存某次调用的用户或权限。 */
public final class CurrentUser {
    private final Supplier<TokenUser> source;
    private final RoleProvider roles;
    private final PermissionChecker permissions;

    public CurrentUser(Supplier<TokenUser> source, RoleProvider roles, PermissionChecker permissions) {
        this.source = source;
        this.roles = roles;
        this.permissions = permissions;
    }

    public Optional<TokenUser> find() {
        return Optional.ofNullable(source.get());
    }

    public TokenUser require() {
        return find().orElseThrow(() -> new SecureException(ResultCode.UN_AUTHORIZED));
    }

    public boolean hasRole(String role) {
        return find().filter(user -> roles.hasRole(user, role)).isPresent();
    }

    public boolean hasPermission(String permission) {
        return find().filter(user -> permissions.hasPermission(user, permission)).isPresent();
    }
}

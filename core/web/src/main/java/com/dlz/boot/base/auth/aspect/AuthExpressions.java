package com.dlz.boot.base.auth.aspect;

import com.dlz.boot.base.auth.util.AuthUtil;
import com.dlz.boot.base.auth.constant.RoleConstant;
import com.dlz.boot.base.auth.PermissionChecker;
import com.dlz.boot.base.auth.RoleProvider;
import java.time.LocalTime;
import java.util.Arrays;

/** SpEL 的根对象。权限数据来源由 PermissionChecker 决定。 */
public record AuthExpressions(RoleProvider roles, PermissionChecker checker) {
    public boolean permitAll() {
        return true;
    }

    public boolean hasAuth() {
        return AuthUtil.getUser() != null;
    }

    public boolean hasRole(String role) {
        return hasAuth() && roles.hasRole(AuthUtil.getUser(), role);
    }

    public boolean hasAnyRole(String... roles) {
        return Arrays.stream(roles).anyMatch(this::hasRole);
    }

    public boolean hasAllRole(String... roles) {
        return Arrays.stream(roles).allMatch(this::hasRole);
    }

    public boolean isAdministrator() {
        return hasRole(RoleConstant.ADMINISTRATOR);
    }

    public boolean isSysAdmin() {
        return hasRole(RoleConstant.ADMIN_SYS);
    }

    public boolean hasPermission(String permission) {
        return hasAuth() && checker.hasPermission(AuthUtil.getUser(), permission);
    }

    public boolean hasTimeAuth(int start, int end) {
        int hour = LocalTime.now().getHour();
        return hour >= start && hour <= end;
    }
}

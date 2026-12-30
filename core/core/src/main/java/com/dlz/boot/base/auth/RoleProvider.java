package com.dlz.boot.base.auth;

import com.dlz.boot.base.auth.model.TokenUser;
import java.util.List;

/** 从可信身份或角色目录解析角色别名。 */
@FunctionalInterface
public interface RoleProvider {
    List<String> roles(TokenUser user);

    default boolean hasRole(TokenUser user, String role) {
        return user != null && roles(user).contains(role);
    }
}

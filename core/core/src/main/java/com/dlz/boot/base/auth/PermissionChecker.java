package com.dlz.boot.base.auth;

import com.dlz.boot.base.auth.model.TokenUser;

/** 由应用、sys 或默认会话策略提供。 */
public interface PermissionChecker {
    boolean hasPermission(TokenUser user, String permission);
}

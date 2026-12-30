package com.dlz.boot.base.auth;

import com.dlz.boot.base.auth.model.TokenUser;
import com.dlz.boot.base.auth.util.ITokenUserExtractor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/** 登录校验成功后由应用把 TokenUser 放入服务端会话。读取时不创建会话。 */
public class SessionUserExtractor implements ITokenUserExtractor {
    public static final String SESSION_USER = TokenUser.class.getName();

    @Override
    public TokenUser getUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && session.getAttribute(SESSION_USER) instanceof TokenUser user ? user : null;
    }
}

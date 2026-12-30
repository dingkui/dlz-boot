package com.dlz.boot.app.comm.secure.config;

import com.dlz.boot.app.comm.secure.util.TokenUtil;
import com.dlz.boot.base.auth.util.ITokenUserExtractor;
import com.dlz.boot.base.auth.model.TokenUser;
import lombok.RequiredArgsConstructor;
import jakarta.servlet.http.HttpServletRequest;

/** 从 jwt-auth 请求头或同名 Cookie 提取已验证身份。 */
@RequiredArgsConstructor
public class JwtTokenUserExtractor implements ITokenUserExtractor {
    private final TokenUtil tokens;

    @Override
    public TokenUser getUser(HttpServletRequest request) {
        return tokens.getUserFromAccessToken(TokenUtil.readToken(request));
    }
}

package com.dlz.boot.app.comm.secure.config;

import com.dlz.boot.app.comm.secure.util.TokenUtil;
import com.dlz.boot.base.auth.model.TokenUser;
import com.dlz.boot.base.auth.util.ITokenUserExtractor;
import com.dlz.boot.base.util.net.WebUtil;

import jakarta.servlet.http.HttpServletRequest;

/**
 * JWT Token用户信息提取器
 * 从Header、Cookie、Parameter三个位置获取token并解析用户信息
 *
 * @author dk
 */
public class JwtTokenUserExtractor implements ITokenUserExtractor {

    @Override
    public TokenUser getUser(HttpServletRequest request) {
        // 1. 从Header中获取token
        String token = request.getHeader(TokenUtil.HEADER);
        
        // 2. 从Cookie中获取token
        if (token == null) {
            token = WebUtil.getCookieVal(TokenUtil.HEADER);
        }
        
        // 3. 从请求参数中获取token
        if (token == null) {
            token = request.getParameter(TokenUtil.HEADER);
        }
        
        // 4. 从accessToken中解析用户信息
        if (token != null) {
            return TokenUtil.getUserFromAccessToken(token);
        }
        
        return null;
    }
}

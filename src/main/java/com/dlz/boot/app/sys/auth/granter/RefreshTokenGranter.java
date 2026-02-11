package com.dlz.boot.app.sys.auth.granter;

import com.dlz.boot.app.sys.auth.provider.ITokenGranter;
import com.dlz.boot.app.sys.auth.utils.TokenUtil;
import com.dlz.boot.comm.api.ResultCode;
import com.dlz.boot.core.secure.exception.SecureException;
import com.dlz.comm.exception.ValidateException;
import com.dlz.comm.util.StringUtils;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;

/**
 * RefreshTokenGranter
 *
 * @author dk
 */
@Component
@AllArgsConstructor
public class RefreshTokenGranter implements ITokenGranter {
    public static final String GRANT_TYPE = "refresh_token";

    @Override
    public Long grant(HttpServletRequest request) {
        String refreshToken = request.getParameter("refresh_token");
        if (StringUtils.isBlank(refreshToken)) {
            throw new ValidateException("token无效");
        }
        final Long userIdFromRefreshToken = TokenUtil.getUserIdFromRefreshToken(refreshToken);
        if (StringUtils.isEmpty(userIdFromRefreshToken)) {
            throw new SecureException(ResultCode.UN_AUTHORIZED,new RuntimeException("刷新缓存失败:"+refreshToken));
        }
        return userIdFromRefreshToken;
    }
}

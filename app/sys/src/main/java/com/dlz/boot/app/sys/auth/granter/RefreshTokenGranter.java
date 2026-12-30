package com.dlz.boot.app.sys.auth.granter;

import com.dlz.boot.app.comm.secure.util.TokenUtil;
import com.dlz.boot.app.sys.auth.provider.ITokenGranter;
import com.dlz.boot.base.api.ResultCode;
import com.dlz.boot.base.auth.exception.SecureException;
import com.dlz.kit.exception.ValidateException;
import com.dlz.kit.util.StringUtils;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;

/**
 * RefreshTokenGranter
 *
 * @author dk
 */
@Component
@AllArgsConstructor
public class RefreshTokenGranter implements ITokenGranter {
    public static final String GRANT_TYPE = "refresh_token";

    private final TokenUtil tokens;

    @Override
    public Long grant(HttpServletRequest request) {
        String refreshToken = request.getParameter("refresh_token");
        if (StringUtils.isBlank(refreshToken)) {
            throw new ValidateException("token无效");
        }
        final Long userIdFromRefreshToken = tokens.consumeRefreshToken(refreshToken);
        if (StringUtils.isEmpty(userIdFromRefreshToken)) {
            throw new SecureException(ResultCode.UN_AUTHORIZED,new RuntimeException("刷新缓存失败"));
        }
        return userIdFromRefreshToken;
    }
}

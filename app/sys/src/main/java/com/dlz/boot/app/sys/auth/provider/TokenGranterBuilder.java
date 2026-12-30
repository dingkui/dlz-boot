package com.dlz.boot.app.sys.auth.provider;

import com.dlz.boot.app.sys.auth.granter.PasswordTokenGranter;
import com.dlz.boot.app.sys.auth.granter.RefreshTokenGranter;
import com.dlz.boot.base.auth.exception.SecureException;
import com.dlz.kit.util.ValUtil;
import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TokenGranterBuilder {
    private final Map<String, ITokenGranter> granters = new ConcurrentHashMap<>();

    public TokenGranterBuilder(PasswordTokenGranter password, RefreshTokenGranter refresh) {
        registGranter(PasswordTokenGranter.GRANT_TYPE, password);
        registGranter(RefreshTokenGranter.GRANT_TYPE, refresh);
    }

    public void registGranter(String grantType, ITokenGranter granter) {
        granters.put(grantType, granter);
    }

    public ITokenGranter getGranter(String grantType) {
        ITokenGranter granter = granters.get(ValUtil.toStr(grantType, PasswordTokenGranter.GRANT_TYPE));
        if (granter == null) {
            throw new SecureException("登录类型不支持");
        }
        return granter;
    }
}

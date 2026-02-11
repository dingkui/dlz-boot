package com.dlz.boot.app.sys.auth.provider;

import com.dlz.boot.app.sys.auth.granter.PasswordTokenGranter;
import com.dlz.boot.app.sys.auth.granter.RefreshTokenGranter;
import com.dlz.boot.core.secure.exception.SecureException;
import com.dlz.comm.util.ValUtil;
import com.dlz.framework.holder.SpringHolder;
import lombok.AllArgsConstructor;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * TokenGranterBuilder
 *
 * @author dk
 */
@AllArgsConstructor
public class TokenGranterBuilder {

	/**
	 * TokenGranter缓存池
	 */
	private static final Map<String, ITokenGranter> GRANTER_POOL = new ConcurrentHashMap<>();

	static {
		GRANTER_POOL.put(PasswordTokenGranter.GRANT_TYPE, SpringHolder.getBean(PasswordTokenGranter.class));
		GRANTER_POOL.put(RefreshTokenGranter.GRANT_TYPE, SpringHolder.getBean(RefreshTokenGranter.class));
	}

	/**
	 * 注册登录器
	 * @param grantType
	 * @param granter
	 */
	public static void registGranter(String grantType,ITokenGranter granter ){
		GRANTER_POOL.put(grantType,granter);
	}

	/**
	 * 获取TokenGranter
	 *
	 * @param grantType 授权类型
	 * @return ITokenGranter
	 */
	public static ITokenGranter getGranter(String grantType) {
		grantType = ValUtil.toStr(grantType, PasswordTokenGranter.GRANT_TYPE);
		ITokenGranter tokenGranter = GRANTER_POOL.get(grantType);
		if (tokenGranter == null) {
			throw new SecureException("grantType:"+grantType+" not regist");
		} else {
			return GRANTER_POOL.get(grantType);
		}
	}

}

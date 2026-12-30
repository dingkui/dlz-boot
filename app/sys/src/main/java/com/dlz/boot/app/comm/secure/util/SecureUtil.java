package com.dlz.boot.app.comm.secure.util;

import com.dlz.boot.app.comm.secure.config.JwtProperties;
import com.dlz.boot.app.comm.secure.model.TokenInfo;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;

import java.util.Calendar;
import java.util.Date;
import java.util.Map;

/**
 * Secure工具类
 *
 * @author dk
 */
@lombok.RequiredArgsConstructor
public class SecureUtil {
    private final JwtProperties properties;
    private final JwtUtil jwt;

    public int getAccessTokenValidity() {
        return properties.getAccessTokenValidity();
    }

    public TokenInfo createJWT(Map<String, Object> user, String audience, String issuer, String tokenType) {
		long nowMillis = System.currentTimeMillis();
        Date now = new Date(nowMillis);
        JwtBuilder builder = Jwts.builder().header().type("JWT").and()
                .issuer(issuer).audience().add(audience).and()
                .signWith(jwt.signingKey(), Jwts.SIG.HS256);
        user.forEach(builder::claim);

		//设置应用id
		builder.claim(TokenUtil.CLIENT_ID, "ma");

		//添加Token过期时间
		long expireMillis;
		if (tokenType.equals(TokenUtil.ACCESS_TOKEN)) {
			expireMillis=getAccessTokenValidity()*1000L;
		} else if (tokenType.equals(TokenUtil.REFRESH_TOKEN)) {
			expireMillis=getAccessTokenValidity()*2000L;
		} else {
			expireMillis = getExpire();
		}
		long expMillis = nowMillis + expireMillis;
		Date exp = new Date(expMillis);
		builder.expiration(exp).notBefore(now);

		//组装Token信息
		TokenInfo tokenInfo = new TokenInfo();
		tokenInfo.setToken(builder.compact());
		tokenInfo.setExpire((int) (expireMillis / 1000L));
		return tokenInfo;
	}

	/**
	 * 获取过期时间(次日凌晨3点)
	 *
	 * @return expire
	 */
	public static long getExpire() {
		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.DAY_OF_YEAR, 1);
		cal.set(Calendar.HOUR_OF_DAY, 3);
		cal.set(Calendar.SECOND, 0);
		cal.set(Calendar.MINUTE, 0);
		cal.set(Calendar.MILLISECOND, 0);
		return cal.getTimeInMillis() - System.currentTimeMillis();
	}
}

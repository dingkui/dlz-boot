package com.dlz.boot.app.comm.secure.util;

import com.dlz.boot.app.comm.secure.model.TokenInfo;
import com.dlz.boot.base.auth.model.TokenUser;
import com.dlz.boot.base.util.net.WebUtil;
import com.dlz.kit.util.ValUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 认证工具类
 *
 * @author dk
 */
@lombok.RequiredArgsConstructor
public class TokenUtil {
    private final JwtUtil jwtUtil;
    private final SecureUtil secureUtil;
    private final JwtSessions sessions;

    private static final String SESSION = "sid";
    public record Pair(TokenInfo access, TokenInfo refresh) {}

    public final static String CAPTCHA_HEADER_KEY = "Captcha-Key";
    public final static String CAPTCHA_HEADER_CODE = "Captcha-Code";
    public final static String USER_TYPE_HEADER_KEY = "User-Type";
    public final static String ACCESS_TOKEN = "access_token";
    public final static String REFRESH_TOKEN = "refresh_token";
    public final static String HEADER = "jwt-auth";
    public final static String BEARER = "bearer";
    public final static String TOKEN_TYPE = "token_type";
    public final static String EXPIRES_IN = "expires_in";
    public final static String USER_ID = "user_id";
    public final static String DEPT_ID = "dept_id";
    public final static String CLIENT_ID = "client_id";
    public static String readToken(HttpServletRequest request) {
        String header = request.getHeader(HEADER);
        return JwtUtil.getToken(header == null ? WebUtil.getCookieVal(request, HEADER) : header);
    }

    public TokenUser getUserFromAccessToken(String token) {
        Claims claims = jwtUtil.parseJWT(JwtUtil.getToken(token));
        if (claims == null || !ACCESS_TOKEN.equals(claims.get(TOKEN_TYPE)) || claims.get("userId") == null) {
            return null;
        }
        Long id = ValUtil.toLong(claims.get("userId"));
        if (!sessions.active(id, claims.get(SESSION, String.class))) {
            return null;
        }
        TokenUser user = new TokenUser();
        user.setUserId(id);
        user.setAccount(claims.get("account", String.class));
        user.setName(claims.get("name", String.class));
        user.setUserType(claims.get("userType", String.class));
        user.setRoleId(claims.get("roleId", String.class));
        user.setPostId(claims.get("postId", String.class));
        user.setDeptId(claims.get("deptId", String.class));
        if (claims.get("roles") instanceof List<?> roles) {
            user.setRoles(roles.stream().filter(String.class::isInstance).map(String.class::cast).toList());
        }
        return user;
    }

    public Pair issue(TokenUser user) {
        String session = sessions.open(user.getUserId());
        return new Pair(accessToken(user, session), refreshToken(user.getUserId(), session));
    }

    public TokenInfo createAccessToken(TokenUser user) {
        return accessToken(user, sessions.open(user.getUserId()));
    }

    private TokenInfo accessToken(TokenUser user, String session) {
        Map<String, Object> param = new HashMap<>(16);
        param.put(TOKEN_TYPE, ACCESS_TOKEN);
        param.put(SESSION, session);
        param.put("userId", user.getUserId());
        param.put("account", user.getAccount());
        param.put("name", user.getName());
        param.put("userType", user.getUserType());
        param.put("roleId", user.getRoleId());
        param.put("roles", user.getRoles());
        param.put("deptId", user.getDeptId());
        param.put("postId", user.getPostId());
        return secureUtil.createJWT(param, "audience", "issuser", ACCESS_TOKEN);
    }

    public TokenInfo createRefreshToken(Long userId) {
        return refreshToken(userId, sessions.open(userId));
    }

    private TokenInfo refreshToken(Long userId, String session) {
        return secureUtil.createJWT(Map.of(TOKEN_TYPE, REFRESH_TOKEN, USER_ID, userId, SESSION, session),
                "audience", "issuser", REFRESH_TOKEN);
    }

    public Long getUserIdFromRefreshToken(String token) {
        return refreshUser(token, false);
    }

    public Long consumeRefreshToken(String token) {
        return refreshUser(token, true);
    }

    private Long refreshUser(String token, boolean consume) {
        Claims claims = jwtUtil.parseJWT(token);
        if (claims == null || !REFRESH_TOKEN.equals(claims.get(TOKEN_TYPE)) || claims.get(USER_ID) == null) {
            return null;
        }
        Long userId = ValUtil.toLong(claims.get(USER_ID));
        String session = claims.get(SESSION, String.class);
        boolean valid = consume ? sessions.close(userId, session) : sessions.active(userId, session);
        return valid ? userId : null;
    }

    public void logout(String token) {
        Claims claims = jwtUtil.parseJWT(token);
        if (claims != null && ACCESS_TOKEN.equals(claims.get(TOKEN_TYPE)) && claims.get("userId") != null) {
            sessions.close(ValUtil.toLong(claims.get("userId")), claims.get(SESSION, String.class));
        }
    }
}

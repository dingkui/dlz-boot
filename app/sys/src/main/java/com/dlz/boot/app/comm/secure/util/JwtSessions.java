package com.dlz.boot.app.comm.secure.util;

import com.dlz.boot.app.comm.secure.config.JwtProperties;
import com.dlz.kit.cache.ICache;
import java.util.UUID;
import org.springframework.beans.factory.ObjectProvider;

/** 只在启用有状态模式时保存会话标识。访问令牌和刷新令牌共享同一个标识。 */
public class JwtSessions {
    private static final String CACHE = "dlz:jwt:sessions";
    private final ICache cache;
    private final boolean single;
    private final int lifetime;

    public JwtSessions(JwtProperties properties, ObjectProvider<ICache> caches) {
        single = Boolean.TRUE.equals(properties.getSingle());
        cache = single || Boolean.TRUE.equals(properties.getState()) ? caches.getObject() : null;
        int seconds = properties.getAccessTokenValidity();
        if (seconds <= 0 || seconds > Integer.MAX_VALUE / 2) {
            throw new IllegalArgumentException("Invalid dlz.boot.jwt.access-token-validity");
        }
        lifetime = seconds * 2;
    }

    private String key(Long userId, String id) {
        return single ? userId.toString() : userId + ":" + id;
    }

    public synchronized String open(Long userId) {
        String id = UUID.randomUUID().toString();
        if (cache != null) {
            cache.put(CACHE, key(userId, id), id, lifetime);
        }
        return id;
    }

    public boolean active(Long userId, String id) {
        return userId != null && (cache == null || (id != null && id.equals(cache.get(CACHE, key(userId, id), String.class))));
    }

    /** 仅注销本次匹配的会话。单点模式下过期请求不能注销已经替代它的新会话。 */
    public synchronized boolean close(Long userId, String id) {
        if (!active(userId, id)) {
            return false;
        }
        if (cache != null) {
            cache.remove(CACHE, key(userId, id));
        }
        return true;
    }
}

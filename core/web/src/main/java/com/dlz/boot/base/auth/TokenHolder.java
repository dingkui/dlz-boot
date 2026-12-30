package com.dlz.boot.base.auth;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/** Outbound service tokens only. Incoming request identity belongs to AuthUtil. */
public final class TokenHolder {
    private final ConcurrentMap<String, TokenInfo> entries = new ConcurrentHashMap<>();

    public TokenInfo getToken(String key) {
        return entries.computeIfAbsent(key, ignored -> new TokenInfo());
    }

    public void remove(String key) {
        entries.remove(key);
    }

    public static final class TokenInfo {
        private String token;
        private int seconds;
        private long expiresAt;

        public synchronized void setExpiresIn(int seconds, String token) {
            this.token = token;
            this.seconds = seconds;
            this.expiresAt = System.currentTimeMillis() + seconds * 1000L;
        }

        public synchronized String getTokenStr() { return token; }
        public synchronized int getExpiresIn() { return seconds; }
        public synchronized boolean isUseful() { return token != null && System.currentTimeMillis() < expiresAt; }
    }
}

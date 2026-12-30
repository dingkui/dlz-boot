package com.dlz.boot.app.sys.auth.utils;

import com.dlz.boot.base.util.crypto.DigestUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.util.StringUtils;
import java.util.regex.Pattern;

/** 兼容 6.x 的两种存量格式，新设密码统一交给 BCrypt。 */
public final class PasswordUtil {
    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();
    private static final Pattern LEGACY = Pattern.compile("[0-9a-fA-F]{40}");
    private static final Pattern SALTED = Pattern.compile("[0-9a-fA-F]{128}");
    private static final Pattern TRANSPORT = Pattern.compile("[0-9a-fA-F]{64}");

    private PasswordUtil() {}

    public static String hash(String input) {
        if (!StringUtils.hasText(input)) {
            throw new IllegalArgumentException("密码不能为空");
        }
        return ENCODER.encode(transport(input));
    }

    public static boolean isLegacy(String stored) {
        return stored != null && LEGACY.matcher(stored).matches();
    }

    public static boolean isTransport(String input) {
        return input != null && TRANSPORT.matcher(input).matches();
    }

    private static String transport(String input) {
        return isTransport(input) ? input : DigestUtil.sha256Hex(input);
    }

    public static boolean verify(String stored, String input) {
        if (!StringUtils.hasText(stored) || !StringUtils.hasText(input)) {
            return false;
        }
        if (isLegacy(stored)) {
            String value = input.length() == 32 ? DigestUtil.hex(input) : DigestUtil.encrypt(input);
            return DigestUtil.slowEquals(stored, value);
        }
        if (SALTED.matcher(stored).matches()) {
            String salt = stored.substring(0, 64);
            return DigestUtil.slowEquals(stored.substring(64), DigestUtil.sha256Hex(salt + transport(input)));
        }
        return stored.startsWith("$2") && ENCODER.matches(transport(input), stored);
    }
}

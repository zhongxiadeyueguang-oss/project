package com.wms.common;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 密码服务：明文存储，便于直接在数据库中查看。
 * 校验时兼容历史 BCrypt / SHA-256 哈希，保证存量账号仍可登录。
 */
@Component
public class PasswordService {

    private static final String BCRYPT_PREFIX = "$2a$";
    private static final String BCRYPT_PREFIX_B = "$2b$";
    private static final String BCRYPT_PREFIX_Y = "$2y$";

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    /**
     * 明文存储：直接返回原始密码
     */
    public String encode(String raw) {
        return raw;
    }

    /**
     * 校验密码：优先按明文比对；兼容存量 BCrypt / SHA-256 哈希
     */
    public boolean matches(String raw, String stored) {
        if (raw == null || stored == null || stored.isBlank()) {
            return false;
        }
        if (isBcrypt(stored)) {
            return encoder.matches(raw, stored);
        }
        // 明文直接比对；若是 64 位十六进制则视为旧版 SHA-256 哈希
        if (stored.length() == 64 && stored.matches("[0-9a-fA-F]+")) {
            return stored.equalsIgnoreCase(Utils.sha256(raw));
        }
        return stored.equals(raw);
    }

    /**
     * 不再需要自动升级
     */
    public boolean needsUpgrade(String stored) {
        return false;
    }

    /**
     * 不做复杂度校验：演示环境允许任意密码（如 123456）
     */
    public void validateComplexity(String raw) {
        // no-op
    }

    private boolean isBcrypt(String stored) {
        return stored.startsWith(BCRYPT_PREFIX) || stored.startsWith(BCRYPT_PREFIX_B)
                || stored.startsWith(BCRYPT_PREFIX_Y);
    }
}

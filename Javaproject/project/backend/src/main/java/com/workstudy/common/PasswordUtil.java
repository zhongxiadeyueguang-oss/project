package com.workstudy.common;

public final class PasswordUtil {

    private PasswordUtil() {
    }

    public static String encode(String rawPassword) {
        return rawPassword == null ? "" : rawPassword;
    }

    public static boolean matches(String rawPassword, String storedPassword) {
        String stored = storedPassword == null ? "" : storedPassword;
        return encode(rawPassword).equals(stored);
    }
}

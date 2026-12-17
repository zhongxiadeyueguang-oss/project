package com.workstudy.common;

import com.workstudy.entity.User;

import java.util.LinkedHashMap;
import java.util.Map;

public final class DtoUtil {

    private DtoUtil() {
    }

    public static Map<String, Object> userMap(User user) {
        Map<String, Object> map = new LinkedHashMap<>();
        if (user == null) {
            return map;
        }
        map.put("id", user.getId());
        map.put("username", user.getUsername());
        map.put("role", user.getRole());
        map.put("realName", user.getRealName());
        map.put("phone", user.getPhone());
        map.put("avatar", user.getAvatar());
        map.put("status", user.getStatus());
        map.put("creditScore", user.getCreditScore());
        map.put("createdAt", user.getCreatedAt());
        return map;
    }

    public static String nz(String value) {
        return value == null ? "" : value.trim();
    }
}

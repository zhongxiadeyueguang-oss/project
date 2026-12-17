package com.workstudy.common;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class PageSupport {

    private PageSupport() {
    }

    public static Pageable pageable(int page, int size) {
        return PageRequest.of(Math.max(page - 1, 0), Math.max(size, 1));
    }

    public static Pageable pageable(int page, int size, Sort sort) {
        return PageRequest.of(Math.max(page - 1, 0), Math.max(size, 1), sort);
    }

    public static Map<String, Object> result(long total, Object list) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("total", total);
        map.put("list", list);
        return map;
    }

    public static Map<String, Object> result(List<?> list) {
        return result(list == null ? 0 : list.size(), list);
    }
}

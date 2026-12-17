package com.wms.common;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.LinkedHashSet;

/**
 * 权限目录：前端角色编辑页按分组展示
 */
public final class PermissionCatalog {

    public record Item(String code, String label) {
    }

    public record Group(String name, List<Item> items) {
    }

    private static final Map<String, List<Item>> GROUPS = new LinkedHashMap<>();

    static {
        GROUPS.put("看板", List.of(
                new Item("dashboard:view", "查看库存看板")));
        GROUPS.put("入库", List.of(
                new Item("inbound:view", "查看入库单"),
                new Item("inbound:create", "创建入库单"),
                new Item("inbound:confirm", "确认入库"),
                new Item("inbound:cancel", "取消入库单")));
        GROUPS.put("出库", List.of(
                new Item("outbound:view", "查看出库单"),
                new Item("outbound:create", "创建出库单"),
                new Item("outbound:cancel", "取消出库单"),
                new Item("outbound:ship", "出库确认")));
        GROUPS.put("拣货", List.of(
                new Item("wave:assign", "生成与指派波次"),
                new Item("wave:pick", "执行拣货")));
        GROUPS.put("库存与库位", List.of(
                new Item("inventory:view", "查看库存"),
                new Item("location:view", "查看库位")));
        GROUPS.put("盘点", List.of(
                new Item("stocktake:view", "查看盘点"),
                new Item("stocktake:write", "生成盘点计划与录入实盘")));
        GROUPS.put("结算", List.of(
                new Item("settlement:view", "查看结算单"),
                new Item("settlement:write", "确认结算")));
        GROUPS.put("仓库负责人", List.of(
                new Item("warehouse:manage", "担任仓库负责人")));
        GROUPS.put("系统管理", List.of(
                new Item("user:manage", "用户管理"),
                new Item("basedata:manage", "基础数据维护（商品/仓库/库位/供应商）"),
                new Item("role:manage", "角色与权限管理"),
                new Item("audit:view", "操作日志审计")));
        GROUPS.put("数据范围", List.of(
                new Item("warehouse:all", "跨仓库查看与操作")));
    }

    private PermissionCatalog() {
    }

    public static List<Group> groups() {
        List<Group> groups = new ArrayList<>();
        GROUPS.forEach((name, items) -> groups.add(new Group(name, items)));
        return groups;
    }

    public static Set<String> allCodes() {
        Set<String> codes = new LinkedHashSet<>();
        GROUPS.values().forEach(items -> items.forEach(item -> codes.add(item.code())));
        return codes;
    }
}

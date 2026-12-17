package com.wms.common;

/**
 * 当前登录用户上下文
 */
public class AuthContext {

    public record LoginUser(Long id, String username, String realName, String role, Long warehouseId,
                            boolean scopeAll, int tokenVersion) {
    }

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    /**
     * 当前账号所属仓库；未绑定仓库且非跨仓角色时直接拒绝，避免回落到任意仓库造成越权
     */
    public static Long warehouseId() {
        LoginUser user = HOLDER.get();
        if (user == null) {
            throw new BizException("登录已过期，请重新登录");
        }
        if (user.warehouseId() == null && !user.scopeAll()) {
            throw new BizException("账号未分配仓库，请联系管理员");
        }
        return user.warehouseId();
    }

    /**
     * 是否具备跨仓数据范围（由角色的 * 或 warehouse:all 权限决定）
     */
    public static boolean isAdmin() {
        LoginUser user = HOLDER.get();
        return user != null && user.scopeAll();
    }

    /**
     * 数据查询范围：跨仓角色为 null（全部仓库），其他角色固定本仓
     */
    public static Long scopeWarehouseId() {
        return isAdmin() ? null : warehouseId();
    }

    /**
     * 按前端选择的仓库取数：仅管理员可按选择切换，其他角色始终本仓
     */
    public static Long scope(Long requested) {
        return isAdmin() ? requested : warehouseId();
    }

    /**
     * 是否允许访问指定仓库的数据
     */
    public static boolean canAccess(Long warehouseId) {
        return warehouseId != null && (isAdmin() || warehouseId().equals(warehouseId));
    }

    public static void clear() {
        HOLDER.remove();
    }
}

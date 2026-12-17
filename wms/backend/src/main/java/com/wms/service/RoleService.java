package com.wms.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wms.common.AuthContext;
import com.wms.common.BizException;
import com.wms.common.PermissionCatalog;
import com.wms.dto.RoleSaveReq;
import com.wms.entity.Role;
import com.wms.entity.RolePermission;
import com.wms.entity.User;
import com.wms.mapper.RoleMapper;
import com.wms.mapper.RolePermissionMapper;
import com.wms.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 角色与权限服务：权限从数据库读取，支持管理员自定义角色
 */
@Service
@RequiredArgsConstructor
public class RoleService {

    private record Cached(boolean enabled, Set<String> permissions, int level) {
    }

    private final RoleMapper roleMapper;
    private final RolePermissionMapper rolePermissionMapper;
    private final UserMapper userMapper;
    private final OperationLogService operationLogService;
    private final Map<String, Cached> cache = new ConcurrentHashMap<>();

    public List<Map<String, Object>> list() {
        List<Role> roles = roleMapper.selectList(new LambdaQueryWrapper<Role>()
                .orderByDesc(Role::getBuiltin).orderByAsc(Role::getId));
        Map<String, List<String>> permMap = rolePermissionMapper.selectList(null).stream()
                .collect(Collectors.groupingBy(RolePermission::getRoleCode,
                        Collectors.mapping(RolePermission::getPerm, Collectors.toList())));
        List<Map<String, Object>> result = new ArrayList<>();
        for (Role role : roles) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", role.getId());
            row.put("code", role.getCode());
            row.put("name", role.getName());
            row.put("description", role.getDescription());
            row.put("level", role.getLevel());
            row.put("builtin", role.getBuiltin());
            row.put("status", role.getStatus());
            row.put("createdAt", role.getCreatedAt());
            row.put("userCount", userMapper.selectCount(new LambdaQueryWrapper<User>()
                    .eq(User::getRole, role.getCode())));
            List<String> perms = new ArrayList<>(permMap.getOrDefault(role.getCode(), List.of()));
            Collections.sort(perms);
            row.put("permissions", perms);
            result.add(row);
        }
        return result;
    }

    /**
     * 可分配给用户的角色：排除超级管理员，且权限级别必须低于当前账号角色
     */
    public List<Map<String, Object>> options() {
        String currentRole = AuthContext.get() == null ? null : AuthContext.get().role();
        return roleMapper.selectList(new LambdaQueryWrapper<Role>()
                        .eq(Role::getStatus, 1)
                        .orderByDesc(Role::getLevel)
                        .orderByAsc(Role::getId))
                .stream()
                .filter(role -> canAssign(currentRole, role.getCode()))
                .map(role -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", role.getId());
                    row.put("code", role.getCode());
                    row.put("name", role.getName());
                    row.put("level", role.getLevel());
                    return row;
                }).toList();
    }

    public List<PermissionCatalog.Group> catalog() {
        return PermissionCatalog.groups();
    }

    @Transactional(rollbackFor = Exception.class)
    public void save(RoleSaveReq req) {
        AuthContext.LoginUser current = AuthContext.get();
        if (current == null) {
            throw new BizException("登录已过期，请重新登录");
        }
        // 角色与权限仅超级管理员可维护，避免高权限角色自行提权
        if (!"ADMIN".equals(current.role())) {
            throw new BizException("仅超级管理员可维护角色与权限");
        }
        // 仅超级管理员可维护角色与权限（已在上方校验），ADMIN 可管理任意级别角色
        Role role;
        String code;
        if (req.id() == null) {
            code = normalizeCode(req.code());
            Long exists = roleMapper.selectCount(new LambdaQueryWrapper<Role>().eq(Role::getCode, code));
            if (exists > 0) {
                throw new BizException("角色编码已存在");
            }
            role = new Role();
            role.setCode(code);
            role.setBuiltin(0);
        } else {
            role = roleMapper.selectById(req.id());
            if (role == null) {
                throw new BizException("角色不存在");
            }
            code = role.getCode();
        }
        role.setName(req.name().trim());
        role.setDescription(req.description());
        role.setStatus(req.status() == null ? 1 : req.status());
        if ("ADMIN".equals(code)) {
            role.setLevel(100);
        } else if (req.level() != null) {
            if (req.level() < 1 || req.level() > 99) {
                throw new BizException("权限级别需在 1-99 之间");
            }
            role.setLevel(req.level());
        } else if (role.getLevel() == null) {
            role.setLevel(10);
        }
        if (req.id() == null) {
            roleMapper.insert(role);
        } else {
            roleMapper.updateById(role);
        }

        List<String> permissions;
        if ("ADMIN".equals(code)) {
            // 超级管理员固定拥有全部权限，避免误操作把系统锁死
            role.setStatus(1);
            roleMapper.updateById(role);
            permissions = List.of("*");
        } else {
            Set<String> allowed = PermissionCatalog.allCodes();
            permissions = req.permissions() == null ? List.of() : req.permissions().stream()
                    .filter(StringUtils::hasText)
                    .map(String::trim)
                    .filter(allowed::contains)
                    .distinct()
                    .sorted()
                    .toList();
        }
        rolePermissionMapper.delete(new LambdaQueryWrapper<RolePermission>()
                .eq(RolePermission::getRoleCode, code));
        for (String perm : permissions) {
            RolePermission rp = new RolePermission();
            rp.setRoleCode(code);
            rp.setPerm(perm);
            rolePermissionMapper.insert(rp);
        }
        cache.remove(code);
        operationLogService.record("系统", req.id() == null ? "新增角色" : "编辑角色",
                "角色 " + role.getCode() + "（" + role.getName() + "），级别 " + role.getLevel()
                        + "，权限 " + permissions.size() + " 项");
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Role role = roleMapper.selectById(id);
        if (role == null) {
            throw new BizException("角色不存在");
        }
        AuthContext.LoginUser current = AuthContext.get();
        if (current == null) {
            throw new BizException("登录已过期，请重新登录");
        }
        if (!"ADMIN".equals(current.role())) {
            throw new BizException("仅超级管理员可维护角色与权限");
        }
        if (role.getBuiltin() != null && role.getBuiltin() == 1) {
            throw new BizException("内置角色不能删除，可停用或调整权限");
        }
        Long users = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getRole, role.getCode()));
        if (users > 0) {
            throw new BizException("该角色下还有用户，不能删除");
        }
        rolePermissionMapper.delete(new LambdaQueryWrapper<RolePermission>()
                .eq(RolePermission::getRoleCode, role.getCode()));
        roleMapper.deleteById(id);
        cache.remove(role.getCode());
        operationLogService.record("系统", "删除角色", "角色 " + role.getCode() + "（" + role.getName() + "）");
    }

    /**
     * 是否启用：角色不存在或停用时返回 false
     */
    public boolean isEnabled(String code) {
        return cached(code).enabled();
    }

    /**
     * 是否拥有某项权限；管理员配置的 * 代表全部权限
     */
    public boolean has(String code, String perm) {
        if (!isEnabled(code)) {
            return false;
        }
        Set<String> perms = cached(code).permissions();
        return perms.contains("*") || perms.contains(perm);
    }

    /**
     * 是否可跨仓库访问：* 或 warehouse:all
     */
    public boolean scopeAll(String code) {
        if (!isEnabled(code)) {
            return false;
        }
        Set<String> perms = cached(code).permissions();
        return perms.contains("*") || perms.contains("warehouse:all");
    }

    public Set<String> permissions(String code) {
        return cached(code).enabled() ? cached(code).permissions() : Set.of();
    }

    public int level(String code) {
        return cached(code).level();
    }

    /**
     * 只能分配比自己级别低的角色，且任何人都不能分配超级管理员
     */
    public boolean canAssign(String currentRole, String targetRole) {
        if (!StringUtils.hasText(currentRole) || "ADMIN".equals(targetRole)) {
            return false;
        }
        if (!isEnabled(targetRole)) {
            return false;
        }
        return level(targetRole) < level(currentRole);
    }

    public String roleName(String code) {
        if (!StringUtils.hasText(code)) {
            return null;
        }
        Role role = roleMapper.selectOne(new LambdaQueryWrapper<Role>()
                .eq(Role::getCode, code).last("limit 1"));
        return role == null ? null : role.getName();
    }

    public String roleDescription(String code) {
        if (!StringUtils.hasText(code)) {
            return null;
        }
        Role role = roleMapper.selectOne(new LambdaQueryWrapper<Role>()
                .eq(Role::getCode, code).last("limit 1"));
        return role == null ? null : role.getDescription();
    }

    public void requireActiveRole(String code) {
        Role role = roleMapper.selectOne(new LambdaQueryWrapper<Role>()
                .eq(Role::getCode, code).last("limit 1"));
        if (role == null || role.getStatus() == null || role.getStatus() != 1) {
            throw new BizException("角色不存在或已停用");
        }
    }

    private Cached cached(String code) {
        if (!StringUtils.hasText(code)) {
            return new Cached(false, Set.of(), 0);
        }
        return cache.computeIfAbsent(code, this::load);
    }

    private Cached load(String code) {
        Role role = roleMapper.selectOne(new LambdaQueryWrapper<Role>()
                .eq(Role::getCode, code).last("limit 1"));
        if (role == null || role.getStatus() == null || role.getStatus() != 1) {
            return new Cached(false, Set.of(), 0);
        }
        Set<String> perms = rolePermissionMapper.selectList(new LambdaQueryWrapper<RolePermission>()
                        .eq(RolePermission::getRoleCode, code))
                .stream().map(RolePermission::getPerm).collect(Collectors.toUnmodifiableSet());
        int level = role.getLevel() == null ? 10 : role.getLevel();
        return new Cached(true, perms, level);
    }

    private String normalizeCode(String code) {
        if (!StringUtils.hasText(code)) {
            throw new BizException("角色编码不能为空");
        }
        String normalized = code.trim().toUpperCase();
        if (!normalized.matches("[A-Z0-9_]{2,30}")) {
            throw new BizException("角色编码只能包含字母、数字和下划线，长度 2-30 位");
        }
        return normalized;
    }
}

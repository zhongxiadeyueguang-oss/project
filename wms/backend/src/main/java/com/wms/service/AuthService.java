package com.wms.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wms.common.AuthContext;
import com.wms.common.BizException;
import com.wms.common.JwtUtil;
import com.wms.common.PasswordService;
import com.wms.common.PermissionCatalog;
import com.wms.dto.LoginReq;
import com.wms.entity.User;
import com.wms.entity.Warehouse;
import com.wms.mapper.UserMapper;
import com.wms.mapper.WarehouseMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCK_MINUTES = 15;

    private final UserMapper userMapper;
    private final WarehouseMapper warehouseMapper;
    private final JwtUtil jwtUtil;
    private final RoleService roleService;
    private final PasswordService passwordService;
    private final OperationLogService operationLogService;

    public Map<String, Object> login(LoginReq req) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, req.username()));
        if (user == null) {
            operationLogService.recordLoginFailure(req.username(), "账号或密码错误");
            throw new BizException("账号或密码错误");
        }
        LocalDateTime now = LocalDateTime.now();
        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(now)) {
            long minutes = Math.max(1, Duration.between(now, user.getLockedUntil()).toMinutes() + 1);
            operationLogService.recordLoginFailure(req.username(), "账号已锁定");
            throw new BizException("账号已锁定，请 " + minutes + " 分钟后再试");
        }
        if (!passwordService.matches(req.password(), user.getPassword())) {
            handleLoginFailure(user);
            throw new BizException("账号或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            operationLogService.recordLoginFailure(req.username(), "账号已被禁用");
            throw new BizException("账号已被禁用");
        }
        try {
            roleService.requireActiveRole(user.getRole());
        } catch (BizException e) {
            operationLogService.recordLoginFailure(req.username(), "账号角色不存在或已停用");
            throw e;
        }
        // 登录成功：清零失败计数；旧 SHA-256 密码自动升级为 BCrypt
        com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<User> unlock =
                new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<User>()
                        .eq(User::getId, user.getId())
                        .set(User::getFailedAttempts, 0)
                        .set(User::getLockedUntil, null);
        if (passwordService.needsUpgrade(user.getPassword())) {
            unlock.set(User::getPassword, passwordService.encode(req.password()));
        }
        if (user.getTokenVersion() == null) {
            user.setTokenVersion(0);
            unlock.set(User::getTokenVersion, 0);
        }
        userMapper.update(null, unlock);
        Warehouse warehouse = warehouseMapper.selectById(user.getWarehouseId());
        int tokenVersion = user.getTokenVersion() == null ? 0 : user.getTokenVersion();
        String token = jwtUtil.create(user.getId(), user.getUsername(), user.getRealName(),
                user.getRole(), user.getWarehouseId(), tokenVersion);
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("realName", user.getRealName());
        userInfo.put("role", user.getRole());
        userInfo.put("roleName", roleService.roleName(user.getRole()));
        userInfo.put("permissions", roleService.permissions(user.getRole()));
        userInfo.put("scopeAll", roleService.scopeAll(user.getRole()));
        userInfo.put("warehouseId", user.getWarehouseId());
        userInfo.put("warehouseName", warehouse == null ? "未分配仓库" : warehouse.getName());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", userInfo);
        operationLogService.recordLogin(user);
        return result;
    }

    /**
     * 登录失败累加：连续 5 次锁定 15 分钟
     */
    private void handleLoginFailure(User user) {
        int attempts = (user.getFailedAttempts() == null ? 0 : user.getFailedAttempts()) + 1;
        if (attempts >= MAX_FAILED_ATTEMPTS) {
            user.setFailedAttempts(0);
            user.setLockedUntil(LocalDateTime.now().plusMinutes(LOCK_MINUTES));
            operationLogService.recordLoginFailure(user.getUsername(),
                    "密码错误次数过多，账号锁定 " + LOCK_MINUTES + " 分钟");
        } else {
            user.setFailedAttempts(attempts);
            operationLogService.recordLoginFailure(user.getUsername(),
                    "密码错误（" + attempts + "/" + MAX_FAILED_ATTEMPTS + "）");
        }
        userMapper.updateById(user);
    }

    /**
     * 自助修改密码：校验原密码与复杂度，成功后递增 token_version 使旧 Token 失效
     */
    public void changePassword(String oldPassword, String newPassword) {
        AuthContext.LoginUser login = AuthContext.get();
        if (login == null) {
            throw new BizException("登录已过期，请重新登录");
        }
        User user = userMapper.selectById(login.id());
        if (user == null) {
            throw new BizException("用户不存在");
        }
        if (!passwordService.matches(oldPassword, user.getPassword())) {
            throw new BizException("原密码不正确");
        }
        passwordService.validateComplexity(newPassword);
        if (newPassword.equals(oldPassword)) {
            throw new BizException("新密码不能与原密码相同");
        }
        user.setPassword(passwordService.encode(newPassword));
        user.setTokenVersion((user.getTokenVersion() == null ? 0 : user.getTokenVersion()) + 1);
        userMapper.updateById(user);
        operationLogService.record("系统", "修改密码", "账号 " + user.getUsername() + " 自助修改密码",
                user.getWarehouseId());
    }

    public Map<String, Object> profile() {
        AuthContext.LoginUser login = AuthContext.get();
        User user = userMapper.selectById(login.id());
        Warehouse warehouse = login.warehouseId() == null ? null : warehouseMapper.selectById(login.warehouseId());
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", login.id());
        userInfo.put("username", login.username());
        userInfo.put("realName", login.realName());
        userInfo.put("role", login.role());
        userInfo.put("roleName", roleService.roleName(login.role()));
        userInfo.put("roleDescription", roleService.roleDescription(login.role()));
        userInfo.put("permissions", roleService.permissions(login.role()));
        userInfo.put("permissionLabels", permissionLabels(login.role()));
        userInfo.put("scopeAll", roleService.scopeAll(login.role()));
        userInfo.put("warehouseId", login.warehouseId());
        userInfo.put("warehouseName", warehouse == null ? "未分配仓库" : warehouse.getName());
        userInfo.put("warehouseCode", warehouse == null ? null : warehouse.getCode());
        userInfo.put("warehouseAddress", warehouse == null ? null : warehouse.getAddress());
        userInfo.put("status", user == null ? null : user.getStatus());
        userInfo.put("createdAt", user == null ? null : user.getCreatedAt());
        return userInfo;
    }

    /**
     * 登出：递增 token_version 使当前 Token 立即失效（拦截器每请求回查版本号）
     */
    @Transactional(rollbackFor = Exception.class)
    public void logout() {
        AuthContext.LoginUser login = AuthContext.get();
        if (login == null) {
            return;
        }
        User user = userMapper.selectById(login.id());
        if (user != null) {
            user.setTokenVersion((user.getTokenVersion() == null ? 0 : user.getTokenVersion()) + 1);
            userMapper.updateById(user);
            operationLogService.record("系统", "登出", "账号 " + user.getUsername() + " 主动登出",
                    user.getWarehouseId());
        }
    }

    /**
     * 将权限编码转换为「分组 · 名称」，用于个人账号信息展示
     */
    private List<String> permissionLabels(String role) {
        Set<String> perms = roleService.permissions(role);
        if (perms.contains("*")) {
            return List.of("全部权限");
        }
        List<String> labels = new ArrayList<>();
        for (PermissionCatalog.Group group : PermissionCatalog.groups()) {
            for (PermissionCatalog.Item item : group.items()) {
                if (perms.contains(item.code())) {
                    labels.add(group.name() + " · " + item.label());
                }
            }
        }
        return labels;
    }
}

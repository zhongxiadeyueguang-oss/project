package com.wms.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.common.AuthContext;
import com.wms.common.BizException;
import com.wms.common.PasswordService;
import com.wms.dto.UserSaveReq;
import com.wms.entity.User;
import com.wms.entity.Warehouse;
import com.wms.mapper.UserMapper;
import com.wms.mapper.WarehouseMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final WarehouseMapper warehouseMapper;
    private final OperationLogService operationLogService;
    private final RoleService roleService;
    private final PasswordService passwordService;

    public IPage<User> page(long page, long size, String kw) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .and(StringUtils.hasText(kw), w -> w.like(User::getUsername, kw).or().like(User::getRealName, kw))
                .eq(!AuthContext.isAdmin(), User::getWarehouseId, AuthContext.warehouseId())
                .orderByAsc(User::getId);
        IPage<User> result = userMapper.selectPage(new Page<>(page, size), wrapper);
        result.getRecords().forEach(u -> u.setPassword(null));
        return result;
    }

    /**
     * 人员下拉选项：按数据范围过滤启用账号，用于拣货员、仓库负责人等选择
     */
    public List<Map<String, Object>> options(Long warehouseId, String perm, String role) {
        Long scope = AuthContext.scope(warehouseId);
        return userMapper.selectList(new LambdaQueryWrapper<User>()
                        .eq(User::getStatus, 1)
                        .eq(scope != null, User::getWarehouseId, scope)
                        .eq(StringUtils.hasText(role), User::getRole, role)
                        .orderByAsc(User::getRealName)
                        .orderByAsc(User::getId))
                .stream()
                .filter(u -> !StringUtils.hasText(perm) || roleService.has(u.getRole(), perm))
                .map(u -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", u.getId());
                    row.put("username", u.getUsername());
                    row.put("realName", u.getRealName());
                    row.put("role", u.getRole());
                    row.put("warehouseId", u.getWarehouseId());
                    return row;
                }).toList();
    }

    public void save(UserSaveReq req) {
        User exists = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, req.username()).last("limit 1"));
        if (exists != null) {
            throw new BizException("账号已存在");
        }
        User user = new User();
        user.setUsername(req.username());
        if (StringUtils.hasText(req.password())) {
            passwordService.validateComplexity(req.password());
            user.setPassword(passwordService.encode(req.password()));
        } else {
            user.setPassword(passwordService.encode("123456"));
        }
        user.setTokenVersion(0);
        user.setFailedAttempts(0);
        user.setRealName(req.realName());
        user.setRole(StringUtils.hasText(req.role()) ? req.role() : "WAREHOUSE");
        if (!roleService.canAssign(AuthContext.get().role(), user.getRole())) {
            throw new BizException("只能分配低于自己权限级别的角色，且不能分配超级管理员");
        }
        roleService.requireActiveRole(user.getRole());
        user.setWarehouseId(resolveWarehouse(req.warehouseId()));
        user.setStatus(req.status() == null ? 1 : req.status());
        userMapper.insert(user);
        operationLogService.record("系统", "新增用户",
                "账号 " + user.getUsername() + "，角色 " + user.getRole(), user.getWarehouseId());
    }

    public void update(Long id, UserSaveReq req) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        requireManageable(user);
        user.setRealName(req.realName());
        if (StringUtils.hasText(req.role()) && !req.role().equals(user.getRole())) {
            if ("ADMIN".equals(user.getRole())) {
                throw new BizException("超级管理员账号的角色不能修改");
            }
            if (!roleService.canAssign(AuthContext.get().role(), req.role())) {
                throw new BizException("只能分配低于自己权限级别的角色，且不能分配超级管理员");
            }
            roleService.requireActiveRole(req.role());
            user.setRole(req.role());
        }
        if (req.warehouseId() != null) {
            user.setWarehouseId(resolveWarehouse(req.warehouseId()));
        }
        if (req.status() != null) {
            user.setStatus(req.status());
        }
        if (StringUtils.hasText(req.password())) {
            passwordService.validateComplexity(req.password());
            user.setPassword(passwordService.encode(req.password()));
            // 管理员改密后旧 Token 立即失效
            user.setTokenVersion((user.getTokenVersion() == null ? 0 : user.getTokenVersion()) + 1);
            user.setFailedAttempts(0);
            user.setLockedUntil(null);
        }
        userMapper.updateById(user);
        if (StringUtils.hasText(req.password())) {
            // updateById 忽略 null 字段，这里显式清空锁定状态
            userMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<User>()
                    .eq(User::getId, id)
                    .set(User::getFailedAttempts, 0)
                    .set(User::getLockedUntil, null));
        }
        operationLogService.record("系统", "编辑用户",
                "账号 " + user.getUsername() + "，角色 " + user.getRole(), user.getWarehouseId());
    }

    private Long resolveWarehouse(Long requested) {
        if (!AuthContext.isAdmin()) {
            return AuthContext.warehouseId();
        }
        return requested == null ? AuthContext.warehouseId() : requested;
    }

    /**
     * 管理员可维护全部账号；其他账号只能维护本仓库中级别更低的账号
     */
    private void requireManageable(User target) {
        AuthContext.LoginUser current = AuthContext.get();
        if (current == null) {
            throw new BizException("登录已过期，请重新登录");
        }
        if ("ADMIN".equals(current.role())) {
            return;
        }
        if (!AuthContext.warehouseId().equals(target.getWarehouseId())) {
            throw new BizException("无权维护其他仓库的账号");
        }
        if (roleService.level(target.getRole()) >= roleService.level(current.role())) {
            throw new BizException("不能维护同级或更高权限级别的账号");
        }
    }

    public void resetPassword(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        requireManageable(user);
        user.setPassword(passwordService.encode("123456"));
        user.setTokenVersion((user.getTokenVersion() == null ? 0 : user.getTokenVersion()) + 1);
        userMapper.updateById(user);
        // updateById 忽略 null 字段，这里显式清空锁定状态
        userMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<User>()
                .eq(User::getId, id)
                .set(User::getFailedAttempts, 0)
                .set(User::getLockedUntil, null));
        operationLogService.record("系统", "重置密码",
                "账号 " + user.getUsername() + "，旧登录凭证已失效", user.getWarehouseId());
    }

    public void delete(Long id) {
        AuthContext.LoginUser loginUser = AuthContext.get();
        if (loginUser != null && loginUser.id().equals(id)) {
            throw new BizException("不能删除当前登录账号");
        }
        if (id == 1L) {
            throw new BizException("内置管理员账号不可删除");
        }
        User target = userMapper.selectById(id);
        if (target == null) {
            throw new BizException("用户不存在");
        }
        requireManageable(target);
        Long managed = warehouseMapper.selectCount(new LambdaQueryWrapper<Warehouse>()
                .eq(Warehouse::getManagerId, id));
        if (managed > 0) {
            throw new BizException("该账号是仓库负责人，请先在仓库管理中更换负责人后再删除");
        }
        userMapper.deleteById(id);
        operationLogService.record("系统", "删除用户",
                target == null ? "用户 ID " + id : "账号 " + target.getUsername(),
                target == null ? null : target.getWarehouseId());
    }
}

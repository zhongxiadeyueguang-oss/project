package com.wms.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.common.AuthContext;
import com.wms.entity.OperationLog;
import com.wms.entity.User;
import com.wms.mapper.OperationLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class OperationLogService {

    private final OperationLogMapper logMapper;

    /**
     * 记录当前登录账号的操作；无登录上下文时忽略
     */
    public void record(String module, String action, String detail) {
        AuthContext.LoginUser user = AuthContext.get();
        record(module, action, detail, user == null ? null : user.warehouseId());
    }

    /**
     * 记录操作并指定业务归属仓库（管理员跨仓操作时使用单据所属仓库）
     */
    public void record(String module, String action, String detail, Long warehouseId) {
        AuthContext.LoginUser user = AuthContext.get();
        if (user == null) {
            return;
        }
        OperationLog log = new OperationLog();
        log.setUserId(user.id());
        log.setUsername(user.username());
        log.setRealName(user.realName());
        log.setRole(user.role());
        log.setWarehouseId(warehouseId == null ? user.warehouseId() : warehouseId);
        log.setModule(module);
        log.setAction(action);
        log.setDetail(trim(detail));
        log.setIp(currentIp());
        log.setCreatedAt(LocalDateTime.now());
        safeInsert(log);
    }

    /**
     * 登录成功时记录（此时尚未建立登录上下文）
     */
    public void recordLogin(User user) {
        if (user == null) {
            return;
        }
        OperationLog log = new OperationLog();
        log.setUserId(user.getId());
        log.setUsername(user.getUsername());
        log.setRealName(user.getRealName());
        log.setRole(user.getRole());
        log.setWarehouseId(user.getWarehouseId());
        log.setModule("登录");
        log.setAction("登录成功");
        log.setDetail("账号 " + user.getUsername() + " 登录系统");
        log.setIp(currentIp());
        log.setCreatedAt(LocalDateTime.now());
        safeInsert(log);
    }

    /**
     * 登录失败审计：此时没有登录上下文，仅记录尝试的账号与失败原因
     */
    public void recordLoginFailure(String username, String reason) {
        OperationLog log = new OperationLog();
        log.setUsername(username);
        log.setModule("登录");
        log.setAction("登录失败");
        log.setDetail(reason);
        log.setIp(currentIp());
        log.setCreatedAt(LocalDateTime.now());
        safeInsert(log);
    }

    public IPage<Map<String, Object>> page(long page, long size, String kw, String module, Long warehouseId) {
        return logMapper.selectLogPage(new Page<>(page, size), kw, module, AuthContext.scope(warehouseId));
    }

    private void safeInsert(OperationLog entry) {
        try {
            logMapper.insert(entry);
        } catch (Exception e) {
            // 审计写入失败不影响主业务流程，但必须留痕便于排查
            log.warn("操作审计写入失败，module={}, action={}", entry.getModule(), entry.getAction(), e);
        }
    }

    private String trim(String detail) {
        if (!StringUtils.hasText(detail)) {
            return null;
        }
        return detail.length() > 240 ? detail.substring(0, 240) : detail;
    }

    private String currentIp() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return null;
        }
        HttpServletRequest request = attrs.getRequest();
        String forwarded = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(forwarded)) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}

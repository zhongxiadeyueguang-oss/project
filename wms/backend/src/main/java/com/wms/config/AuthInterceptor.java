package com.wms.config;

import com.wms.common.AuthContext;
import com.wms.common.JwtUtil;
import com.wms.common.RequirePerm;
import com.wms.entity.User;
import com.wms.mapper.UserMapper;
import com.wms.service.RoleService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;

@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final RoleService roleService;
    private final UserMapper userMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }
        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            return reject(response);
        }
        try {
            AuthContext.LoginUser parsed = jwtUtil.parse(auth.substring(7));
            // 每次请求回查账号：禁用、删除或调整角色后旧 Token 立即失效/生效
            User dbUser = parsed.id() == null ? null : userMapper.selectById(parsed.id());
            if (dbUser == null || !parsed.username().equals(dbUser.getUsername())) {
                return reject(response);
            }
            if (dbUser.getStatus() == null || dbUser.getStatus() != 1) {
                return forbidden(response);
            }
            if (!roleService.isEnabled(dbUser.getRole())) {
                return forbidden(response);
            }
            // 改密、重置密码或强制下线后 token_version 递增，旧 Token 立即失效
            int dbVersion = dbUser.getTokenVersion() == null ? 0 : dbUser.getTokenVersion();
            if (parsed.tokenVersion() != dbVersion) {
                return reject(response);
            }
            AuthContext.LoginUser user = new AuthContext.LoginUser(
                    dbUser.getId(), dbUser.getUsername(), dbUser.getRealName(), dbUser.getRole(),
                    dbUser.getWarehouseId(), roleService.scopeAll(dbUser.getRole()), dbVersion);
            AuthContext.set(user);
            RequirePerm perm = resolvePerm(handler);
            if (perm != null && Arrays.stream(perm.value())
                    .noneMatch(p -> roleService.has(user.role(), p))) {
                AuthContext.clear();
                return forbidden(response);
            }
            return true;
        } catch (io.jsonwebtoken.JwtException | IllegalArgumentException e) {
            return reject(response);
        }
    }

    private RequirePerm resolvePerm(Object handler) {
        if (!(handler instanceof HandlerMethod method)) {
            return null;
        }
        RequirePerm perm = method.getMethodAnnotation(RequirePerm.class);
        return perm != null ? perm : method.getBeanType().getAnnotation(RequirePerm.class);
    }

    private boolean forbidden(HttpServletResponse response) throws Exception {
        response.setStatus(403);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":403,\"message\":\"当前账号无该操作权限或角色已停用\"}");
        return false;
    }

    private boolean reject(HttpServletResponse response) throws Exception {
        response.setStatus(401);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":401,\"message\":\"登录已过期，请重新登录\"}");
        return false;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        AuthContext.clear();
    }
}

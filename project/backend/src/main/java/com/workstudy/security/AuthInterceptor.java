package com.workstudy.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.workstudy.common.ApiResponse;
import com.workstudy.entity.User;
import com.workstudy.repository.UserRepository;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;
    private final UserRepository userRepository;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }
        String token = resolveToken(request);
        String denyMessage = null;
        if (token != null) {
            try {
                Claims claims = jwtUtil.parse(token);
                Long userId = Long.valueOf(claims.getSubject());
                String role = claims.get("role", String.class);
                User user = userRepository.findById(userId).orElse(null);
                if (user == null) {
                    denyMessage = "账号不存在或已被删除，请重新登录";
                } else if (!Integer.valueOf(1).equals(user.getStatus())) {
                    denyMessage = "账号已被停用，请联系管理员";
                } else {
                    UserContext.set(userId, role);
                }
            } catch (Exception ignored) {
                UserContext.clear();
            }
        }
        String uri = request.getRequestURI();
        boolean whiteListed = uri.startsWith("/api/auth/") || uri.equals("/error") || uri.startsWith("/error/");
        if (whiteListed) {
            return true;
        }
        if (UserContext.getUserId() == null) {
            writeUnauthorized(response, denyMessage == null ? "未登录或登录已过期，请重新登录" : denyMessage);
            return false;
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    private String resolveToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header == null) {
            return null;
        }
        String value = header.trim();
        if (value.startsWith("Bearer ")) {
            value = value.substring(7).trim();
        }
        return value.isEmpty() ? null : value;
    }

    private void writeUnauthorized(HttpServletResponse response, String message) throws Exception {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(objectMapper.writeValueAsString(ApiResponse.fail(message)));
    }
}

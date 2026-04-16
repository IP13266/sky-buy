package com.example.interceptor;

import com.example.common.exception.NotLoginException;
import com.example.common.util.SensitiveUtils;
import com.example.service.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private static final ThreadLocal<Long> USER_ID_CONTEXT = new ThreadLocal<>();

    private final JwtService jwtService;

    public static Long getUserId() {
        return USER_ID_CONTEXT.get();
    }

    public static void setUserId(Long userId) {
        USER_ID_CONTEXT.set(userId);
    }

    public static void clear() {
        USER_ID_CONTEXT.remove();
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String token = extractToken(request);
        if (token == null) {
            log.warn("请求未携带Token: path={}", request.getRequestURI());
            throw new NotLoginException("请先登录");
        }

        Long userId = jwtService.getUserIdFromToken(token);
        if (userId == null) {
            log.warn("Token无效或已过期: path={}", request.getRequestURI());
            throw new NotLoginException("登录已过期，请重新登录");
        }

        setUserId(userId);
        log.debug("用户认证成功: userId={}, path={}", SensitiveUtils.maskPhone(String.valueOf(userId)), request.getRequestURI());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        clear();
    }

    private String extractToken(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            return authorization.substring(7);
        }
        return null;
    }
}

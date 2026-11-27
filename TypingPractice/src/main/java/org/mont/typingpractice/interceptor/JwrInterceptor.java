package org.mont.typingpractice.interceptor;

import io.jsonwebtoken.Claims;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.mont.typingpractice.annotation.RequireRole;
import org.mont.typingpractice.util.JwtUtil;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Slf4j
@Component
public class JwrInterceptor implements HandlerInterceptor {

    @Resource
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) return true;

        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            return writeError(response, 401, "未登录或 token 缺失");
        }

        String role;
        try {
            Claims claims = jwtUtil.parseToken(auth.substring(7));

            request.setAttribute("userId", Long.valueOf(claims.getSubject()));
            request.setAttribute("username", claims.get("username", String.class));

            role = claims.get("role", String.class);

            request.setAttribute("role", role);
        } catch (Exception e) {
            return writeError(response, 401, "Token 已过期或失效");
        }

        if (handler instanceof HandlerMethod hm) {
            RequireRole ann = hm.getMethodAnnotation(RequireRole.class);
            if (ann == null) ann = hm.getBeanType().getAnnotation(RequireRole.class);
            if (ann != null && !ann.value().equals(role)) {
                return writeError(response, 403, "权限不足，需要角色: " + ann.value());
            }
        }

        return true;
    }

    private boolean writeError(HttpServletResponse response, int status, String msg) throws Exception {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":" + status + ",\"msg\":\"" + msg + "\"}");
        log.warn("已书写错误{}", "{\"code\":" + status + ",\"msg\":\"" + msg + "\"}");
        return false;
    }
}

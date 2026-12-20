package com.example.projectt.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * REST API: anyone may read the product catalog,
 * every other /api request needs the manager to be logged in (same session as the admin panel).
 */
@Component
public class ApiAuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String path = request.getRequestURI();
        boolean readsCatalog = request.getMethod().equals("GET")
                && path.startsWith("/api/products")
                && !path.contains("/deliveries")
                && !path.contains("/stats");
        if (readsCatalog) {
            return true;
        }

        HttpSession session = request.getSession(false);
        if (session != null && Boolean.TRUE.equals(session.getAttribute(SessionKeys.ADMIN))) {
            return true;
        }

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401
        response.setContentType("application/json");
        response.getWriter().write("{\"status\":401,\"error\":\"Unauthorized\",\"message\":\"Sign in as the manager first\"}");
        return false;
    }
}

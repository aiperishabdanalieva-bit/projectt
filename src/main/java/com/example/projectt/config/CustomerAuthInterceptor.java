package com.example.projectt.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** Checkout and "My orders" need a logged-in customer; otherwise go to the login page and come back after. */
@Component
public class CustomerAuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(SessionKeys.CUSTOMER_ID) != null) {
            return true;
        }
        String back = request.getRequestURI().substring(request.getContextPath().length());
        response.sendRedirect(request.getContextPath() + "/login?next=" + URLEncoder.encode(back, StandardCharsets.UTF_8));
        return false;
    }
}

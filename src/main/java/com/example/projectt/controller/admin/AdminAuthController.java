package com.example.projectt.controller.admin;

import com.example.projectt.config.SessionKeys;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Controller
public class AdminAuthController {

    private final String adminPassword;

    public AdminAuthController(@Value("${store.admin.password}") String adminPassword) {
        this.adminPassword = adminPassword;
    }

    @GetMapping("/admin/login")
    public String loginPage(HttpSession session) {
        if (Boolean.TRUE.equals(session.getAttribute(SessionKeys.ADMIN))) {
            return "redirect:/admin";
        }
        return "admin/login";
    }

    @PostMapping("/admin/login")
    public String login(@RequestParam String password, HttpSession session, Model model) {
        boolean ok = MessageDigest.isEqual(password.getBytes(StandardCharsets.UTF_8),
                adminPassword.getBytes(StandardCharsets.UTF_8));
        if (!ok) {
            model.addAttribute("error", "Wrong password");
            return "admin/login";
        }
        session.setAttribute(SessionKeys.ADMIN, true);
        return "redirect:/admin";
    }

    @PostMapping("/admin/logout")
    public String logout(HttpSession session) {
        session.removeAttribute(SessionKeys.ADMIN);
        return "redirect:/admin/login";
    }
}

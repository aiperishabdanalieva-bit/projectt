package com.example.projectt.controller.admin;

import com.example.projectt.config.SessionKeys;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;


@Controller
public class AdminAuthController {

    private final String adminUsername;
    private final String adminPassword;

    public AdminAuthController(@Value("${store.admin.username}") String adminUsername,
                               @Value("${store.admin.password}") String adminPassword) {
        this.adminUsername = adminUsername;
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
    public String login(@RequestParam String username, @RequestParam String password,
                        HttpSession session, Model model) {
        if (!username.trim().equals(adminUsername) || !password.equals(adminPassword)) {
            model.addAttribute("error", "Wrong login or password");
            model.addAttribute("username", username);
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

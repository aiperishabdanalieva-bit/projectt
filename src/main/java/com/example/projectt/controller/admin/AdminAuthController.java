package com.example.projectt.controller.admin;

import com.example.projectt.config.SessionKeys;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;

/** The manager signs in on the common /login page (see AccountController); here only the sign out. */
@Controller
public class AdminAuthController {

    @PostMapping("/admin/logout")
    public String logout(HttpSession session) {
        session.removeAttribute(SessionKeys.ADMIN);
        return "redirect:/";
    }
}

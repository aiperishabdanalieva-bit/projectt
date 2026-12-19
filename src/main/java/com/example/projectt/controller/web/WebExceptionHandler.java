package com.example.projectt.controller.web;

import com.example.projectt.exception.NotFoundException;
import com.example.projectt.exception.StoreException;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Shows a friendly error page instead of a stack trace. */
@ControllerAdvice(basePackages = {"com.example.projectt.controller.web", "com.example.projectt.controller.admin"})
public class WebExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public String notFound(NotFoundException e, Model model, HttpServletResponse response) {
        response.setStatus(404);
        model.addAttribute("title", "Not found");
        model.addAttribute("message", e.getMessage());
        return "error";
    }

    @ExceptionHandler({StoreException.class, IllegalArgumentException.class, MethodArgumentTypeMismatchException.class})
    public String badRequest(Exception e, Model model, HttpServletResponse response) {
        response.setStatus(400);
        model.addAttribute("title", "Something went wrong");
        model.addAttribute("message", e.getMessage());
        return "error";
    }
}

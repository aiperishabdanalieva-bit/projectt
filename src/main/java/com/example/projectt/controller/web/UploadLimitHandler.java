package com.example.projectt.controller.web;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/** A too large upload is rejected before any controller runs, so it gets its own global handler. */
@ControllerAdvice
public class UploadLimitHandler {

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String tooLarge(Model model, HttpServletResponse response) {
        response.setStatus(413);
        model.addAttribute("title", "File is too large");
        model.addAttribute("message", "The uploaded file is larger than 5 MB. Go back and choose a smaller picture.");
        return "error";
    }
}

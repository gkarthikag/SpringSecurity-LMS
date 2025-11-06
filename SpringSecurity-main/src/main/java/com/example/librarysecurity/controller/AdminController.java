package com.example.librarysecurity.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping
public class AdminController {

    @GetMapping("/users")
    public String users(Model model) {
        List<String> users = Arrays.asList("admin (ADMIN)", "librarian (LIBRARIAN)", "student (STUDENT)", "guest (GUEST)");
        model.addAttribute("users", users);
        return "users";
    }

    @GetMapping("/admin/reports")
    public String reports(Model model, Authentication auth) {
        model.addAttribute("reportTitle", "Monthly Library Report");
        model.addAttribute("generatedBy", auth.getName());
        return "admin-reports";
    }
}

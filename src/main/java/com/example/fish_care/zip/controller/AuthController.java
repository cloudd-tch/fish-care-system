package com.example.fish_care.zip.controller;

import com.example.fish_care.zip.exception.BusinessRuleException;
import com.example.fish_care.zip.exception.ForbiddenActionException;
import com.example.fish_care.zip.model.Role;
import com.example.fish_care.zip.model.User;
import com.example.fish_care.zip.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    // start page
    @GetMapping("/")
    public String home(HttpSession session) {
        String role = (String) session.getAttribute("role");
        if ("OWNER".equals(role)) {
            return "redirect:/owner";
        }
        if ("AQUARIST".equals(role)) {
            return "redirect:/aquarist";
        }
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam("username") String username,
                        @RequestParam("password") String password,
                        HttpSession session, Model model) {
        try {
            User user = userService.login(username, password);
            // the session remembers who is logged in
            session.setAttribute("userId", user.getId());
            session.setAttribute("userName", user.getName());
            session.setAttribute("role", user.getRole().name());
        } catch (ForbiddenActionException e) {
            model.addAttribute("error", e.getMessage());
            return "login";
        }
        return "redirect:/";
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("roles", Role.values());
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam("name") String name,
                           @RequestParam("username") String username,
                           @RequestParam("password") String password,
                           @RequestParam("role") Role role,
                           Model model) {
        try {
            userService.register(name, username, password, role);
        } catch (BusinessRuleException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("roles", Role.values());
            return "register";
        }
        return "redirect:/login";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}

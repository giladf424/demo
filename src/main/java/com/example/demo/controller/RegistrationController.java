package com.example.demo.controller;

import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RegistrationController {

    @Autowired
    private UserService userService;

    // First-time setup
    @GetMapping("/setup")
    public String showSetupPage(Model model) {
        if (!userService.isFirstUser()) {
            return "redirect:/login";  // Already have users
        }
        model.addAttribute("isSetup", true);
        return "register";
    }

    @PostMapping("/setup")
    public String setupFirstAdmin(@RequestParam("username") String username,
                                   @RequestParam("password") String password,
                                   Model model) {
        try {
            userService.registerFirstAdmin(username, password);
            return "redirect:/login?setup=success";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("isSetup", true);
            return "register";
        }
    }

    // Regular registration
    @GetMapping("/register")
    public String showRegistrationPage(Model model) {
        if (userService.isFirstUser()) {
            return "redirect:/setup";  // Redirect to setup if first user
        }
        model.addAttribute("isSetup", false);
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@RequestParam("username") String username,
                                @RequestParam("password") String password,
                                Model model) {
        try {
            userService.registerUser(username, password, false);
            return "redirect:/login?registered=true";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("isSetup", false);
            return "register";
        }
    }
}
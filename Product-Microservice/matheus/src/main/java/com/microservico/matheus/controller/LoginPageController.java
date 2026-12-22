package com.microservico.matheus.controller;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@Profile("admin")
public class LoginPageController {
    @GetMapping("/login")
    public String login() {
        return "forward:/login.html";
    }

    @GetMapping("/")
    public String adminHome() {
        return "redirect:/gestao.html";
    }
}

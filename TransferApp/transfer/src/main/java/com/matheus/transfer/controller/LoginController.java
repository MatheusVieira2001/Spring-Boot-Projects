package com.matheus.transfer.controller;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Hidden
@Controller
public class LoginController {

    @GetMapping("/login")
    public String login() {
      return "redirect:/";
    }
}

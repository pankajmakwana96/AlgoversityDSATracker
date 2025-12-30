package com.dsaprep.api.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller for serving the custom login page
 */
@Controller
public class LoginController {

    /**
     * Serve custom login page showing both OAuth2 and REST API login options
     */
    @GetMapping("/login")
    public String login() {
        return "login";
    }
}

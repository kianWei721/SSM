package com.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Modern workspace entry point; legacy JSP routes remain available separately. */
@Controller
public class PortalController {
    @GetMapping("/")
    public String home() { return "redirect:/app/index.html"; }
}

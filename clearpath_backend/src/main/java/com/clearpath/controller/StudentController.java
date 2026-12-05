package com.clearpath.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/student")
@SecurityRequirement(name = "bearerAuth")
public class StudentController {

    @GetMapping("/dashboard")
    public String dashboard() {
        return "Welcome Student";
    }
}

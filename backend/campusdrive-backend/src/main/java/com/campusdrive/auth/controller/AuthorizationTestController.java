package com.campusdrive.auth.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthorizationTestController {

    @GetMapping("/api/admin/test")
    public String adminTest() {
        return "Admin access successful";
    }

    @GetMapping("/api/student/test")
    public String studentTest() {
        return "Student access successful";
    }
}
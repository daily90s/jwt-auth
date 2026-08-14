package org.example.jwtauth.admin.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @GetMapping("/test")
    public ResponseEntity<String> test() {

        return ResponseEntity.ok("관리자 접근 성공");
    }
}
package com.example.slowmode.controller;

import com.example.slowmode.domain.User;
import com.example.slowmode.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@CrossOrigin("*")
public class UserController {
    @Autowired
    private UserService userService;

    @GetMapping("/check")
    public ResponseEntity<?> checkUsername(@RequestParam String username) {
    User user = userService.findUserByUsername(username);
    if (user != null) {
        return ResponseEntity.status(409).body("중복된 아이디");
    }
    return ResponseEntity.ok("사용 가능");
    }
}

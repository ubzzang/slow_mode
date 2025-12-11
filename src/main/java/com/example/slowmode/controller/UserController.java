package com.example.slowmode.controller;

import com.example.slowmode.domain.User;
import com.example.slowmode.security.UserPrincipal;
import com.example.slowmode.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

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

    @GetMapping("/me")
    public User getMyInfo(@AuthenticationPrincipal UserPrincipal principal) {
        return userService.findById(principal.getId());
    }

    @PutMapping("/password")
    public void changePassword(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody Map<String, String> body) {

        String password = body.get("password");
        String newPassword = body.get("newPassword");

        userService.changePassword(principal.getId(), password, newPassword);
    }


    @DeleteMapping("/delete")
    public void deleteMe(@AuthenticationPrincipal UserPrincipal principal) {
        userService.deleteUser(principal.getId());
    }

}

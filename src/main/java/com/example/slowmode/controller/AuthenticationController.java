package com.example.slowmode.controller;

import com.example.slowmode.domain.User;
import com.example.slowmode.service.AuthenticationService;
import com.example.slowmode.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/authentication")
@RequiredArgsConstructor
@CrossOrigin("*")
public class AuthenticationController {
    private final AuthenticationService authenticationService;
    private final UserService userService;

    @PostMapping("/sign-up")
    public ResponseEntity<Object> signUp(@RequestBody User user){
        if(userService.findUserByUsername(user.getUsername())!=null){
            System.out.println("⭐ sign-up 들어옴");
            return new ResponseEntity<>(HttpStatus.CONFLICT); //409 :인증실패
        }
        return new ResponseEntity<>(userService.saveUser(user), HttpStatus.CREATED);
    }
    @PostMapping("sign-in")
    public ResponseEntity<Object> signIn(@RequestBody User user){
        return new ResponseEntity<>(authenticationService.singInAndReturnJWT(user), HttpStatus.OK);
    }

}

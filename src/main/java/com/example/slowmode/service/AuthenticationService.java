package com.example.slowmode.service;


import com.example.slowmode.domain.User;

public interface AuthenticationService {
    public User singInAndReturnJWT(User signInRequest);
}

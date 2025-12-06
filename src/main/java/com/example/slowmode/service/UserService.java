package com.example.slowmode.service;


import com.example.slowmode.domain.User;

import java.util.List;

public interface UserService {
    User saveUser(User user);
    User findUserByUsername(String username);
    void deleteUser(Long id);
    List<User> findAllUsers();
}

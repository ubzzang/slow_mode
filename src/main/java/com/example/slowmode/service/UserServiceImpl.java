package com.example.slowmode.service;

import com.example.slowmode.domain.Role;
import com.example.slowmode.domain.User;
import com.example.slowmode.repository.DailyScoreRepository;
import com.example.slowmode.repository.UserHabitRepository;
import com.example.slowmode.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@Log4j2
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final UserHabitService userHabitService;
    private final UserHabitRepository userHabitRepository;
    private final DailyScoreRepository  dailyScoreRepository;

    @Override
    public User saveUser(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(Role.USER);
        //user.setCreateTime(LocalDateTime.now());
        user.setLevel(1);

        User saved = userRepository.save(user);

        userHabitService.registerDefaultHabits(saved);

        return userRepository.save(user);
    }

    @Override
    public User findUserByUsername(String username) {
        User user = userRepository.findByUsername(username);
        return user;
    }
    @Override
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Override
    public void deleteUser(Long id) {
        dailyScoreRepository.deleteByUserId(id);
        userHabitRepository.deleteByUserId(id);
        userRepository.deleteById(id);
    }


    @Override
    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    public void changePassword(Long userId, String password, String newPassword) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("현재 비밀번호가 틀렸습니다.");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }



}

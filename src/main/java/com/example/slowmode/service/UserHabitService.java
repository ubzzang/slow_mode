package com.example.slowmode.service;

import com.example.slowmode.domain.User;
import com.example.slowmode.domain.UserHabit;
import com.example.slowmode.dto.UserHabitDTO;

import java.util.List;

public interface UserHabitService {
    void registerDefaultHabits(User user);
    List<UserHabit> getUserHabits(Long userId);
    List<UserHabitDTO> reshuffle(Long userId);
}

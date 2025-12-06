package com.example.slowmode.service;

import com.example.slowmode.domain.Habit;
import com.example.slowmode.dto.HabitDTO;

import java.util.List;

public interface HabitService {
    List<HabitDTO> getBadHabit();
    void reportBadHabits(Long userId, List<Long> habitIds);
}


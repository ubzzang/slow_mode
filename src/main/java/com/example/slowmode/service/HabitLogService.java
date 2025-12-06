package com.example.slowmode.service;

import java.util.List;

public interface HabitLogService {
    void checkHabit(Long userHabitId);
    void checkHabitBatch(Long userId, List<Long> ids);
}

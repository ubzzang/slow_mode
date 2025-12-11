package com.example.slowmode.service;

import java.util.List;
import java.util.Map;

public interface HabitLogService {
    void checkHabit(Long userHabitId);
    void checkHabitBatch(Long userId, List<Long> ids);
    List<Map<String, Object>> getTop3Habits(Long userId, int year, int month);
    List<Map<String, Object>> getMonthlyTaskDetails(Long userId, int year, int month);
}

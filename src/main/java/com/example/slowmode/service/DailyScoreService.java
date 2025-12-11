package com.example.slowmode.service;

import com.example.slowmode.domain.DailyScore;

import java.time.LocalDate;
import java.util.Map;

public interface DailyScoreService {
    void calculateDailyScore(Long userId, LocalDate date);
    Map<LocalDate, Integer> getMonthlyProgress(Long userId, int year, int month);
    DailyScore getDailyScore(Long userId, LocalDate date);
    Map<String, Object> getMonthlyAverage(Long userId, int year, int month);
}
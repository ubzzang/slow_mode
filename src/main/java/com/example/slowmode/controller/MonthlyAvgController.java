package com.example.slowmode.controller;

import com.example.slowmode.repository.UserHabitRepository;
import com.example.slowmode.security.UserPrincipal;
import com.example.slowmode.service.DailyScoreService;
import com.example.slowmode.service.HabitLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/month")
public class MonthlyAvgController {
    private final DailyScoreService dailyScoreService;
    private final HabitLogService habitLogService;
    private final UserHabitRepository  userHabitRepository;

    /** 이번달 통계(전체 평균 + 카테고리별 평균) */
    @GetMapping("/average")
    public ResponseEntity<?> getMonthlyAverage(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestParam int year,
            @RequestParam int month
    ) {
        Long userId = userPrincipal.getId();

        return ResponseEntity.ok(
                dailyScoreService.getMonthlyAverage(userId, year, month)
        );
    }
    @GetMapping("/top3")
    public ResponseEntity<?> getTop3(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestParam int year,
            @RequestParam int month
    ){
        return ResponseEntity.ok(
                habitLogService.getTop3Habits(userPrincipal.getId(), year, month)
        );
    }
    @GetMapping("/monthly-task-details")
    public ResponseEntity<?> getMonthlyTaskDetails(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestParam int year,
            @RequestParam int month
    ) {
        return ResponseEntity.ok(
                habitLogService.getMonthlyTaskDetails(userPrincipal.getId(), year, month)
        );
    }

}

package com.example.slowmode.controller;

import com.example.slowmode.security.UserPrincipal;
import com.example.slowmode.service.DailyScoreService;
import com.example.slowmode.service.HabitLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/habit-logs")
public class HabitLogController {
    private final HabitLogService habitLogService;
    private final DailyScoreService dailyScoreService;

    @PostMapping("/check")
    public ResponseEntity<?> checkHabit(@RequestParam Long userHabitId) {
        habitLogService.checkHabit(userHabitId);
        return ResponseEntity.ok().build();
    }
    @PostMapping("/check-batch")
    public ResponseEntity<?> checkHabitBatch(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestBody List<Long> ids
    ) {
        Long userId = userPrincipal.getId();
        habitLogService.checkHabitBatch(userId, ids);
        dailyScoreService.calculateDailyScore(userId, LocalDate.now());


        return ResponseEntity.ok().build();
    }




}
package com.example.slowmode.controller;

import com.example.slowmode.security.UserPrincipal;
import com.example.slowmode.service.DailyScoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/daily-scores")
@RequiredArgsConstructor
public class DailyScoreController {

    private final DailyScoreService dailyScoreService;

    @GetMapping("/month")
    public ResponseEntity<?> getMonthlyProgress(
            @AuthenticationPrincipal UserPrincipal user,
            @RequestParam int year,
            @RequestParam int month
    ) {
        Long userId = user.getId();
        return ResponseEntity.ok(dailyScoreService.getMonthlyProgress(userId, year, month));
    }

    @PostMapping("/recalculate")
    public ResponseEntity<?> recalcDay(
            @AuthenticationPrincipal UserPrincipal user,
            @RequestParam String date
    ) {
        dailyScoreService.calculateDailyScore(user.getId(), java.time.LocalDate.parse(date));
        return ResponseEntity.ok("Daily score recalculated.");
    }

    @GetMapping("/today")
    public ResponseEntity<?> getTodayScore(
            @AuthenticationPrincipal UserPrincipal user
    ) {
        Long userId = user.getId();
        return ResponseEntity.ok(
                dailyScoreService.getDailyScore(userId, java.time.LocalDate.now())
        );
    }

}

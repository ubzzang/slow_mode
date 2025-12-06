package com.example.slowmode.controller;

import com.example.slowmode.dto.HabitDTO;
import com.example.slowmode.service.HabitService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/api/habits")
public class HabitController {

    private final HabitService habitService;

    /**
     * 🟢 1) 나쁜 습관 목록 가져오기
     */
    @GetMapping("/bad")
    public ResponseEntity<List<HabitDTO>> getBadHabits() {
        List<HabitDTO> badHabits = habitService.getBadHabit();
        return ResponseEntity.ok(badHabits);
    }

    @PostMapping("/report-bad-batch")
    public ResponseEntity<?> reportBadHabits(
            @RequestBody List<Long> habitIds,
            @AuthenticationPrincipal com.example.slowmode.security.UserPrincipal principal
    ) {
        Long userId = principal.getId();
        habitService.reportBadHabits(userId, habitIds);

        return ResponseEntity.ok("신고 처리 완료");
    }
}

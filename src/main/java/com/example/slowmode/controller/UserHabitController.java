package com.example.slowmode.controller;

import com.example.slowmode.domain.Habit;
import com.example.slowmode.domain.UserHabit;
import com.example.slowmode.dto.HabitDTO;
import com.example.slowmode.dto.UserHabitDTO;
import com.example.slowmode.repository.HabitLogRepository;
import com.example.slowmode.security.UserPrincipal;
import com.example.slowmode.service.DailyScoreService;
import com.example.slowmode.service.UserHabitService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/user-habits")
public class UserHabitController {
    private final UserHabitService userHabitService;
    private final HabitLogRepository habitLogRepository;
    private final DailyScoreService dailyScoreService; // ⭐ 추가

    @GetMapping("/me")
    public List<UserHabitDTO> getMyHabits(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        Long userId = userPrincipal.getId();

        List<UserHabit> list = userHabitService.getUserHabits(userId);

        return list.stream().map(uh -> {
            Habit h = uh.getHabit();

            // 오늘 체크 여부 조회
            boolean done = habitLogRepository
                    .existsByUserHabitIdAndDate(uh.getId(), LocalDate.now());

            UserHabitDTO dto = new UserHabitDTO();
            dto.setId(uh.getId());
            dto.setUserId(userId);
            dto.setHabitId(h.getId());
            dto.setIsActive(uh.getIsActive());
            dto.setCreatedAt(uh.getCreatedAt().toString());

            dto.setName(h.getName());
            dto.setIconKey(h.getIconKey());
            dto.setDifficulty(h.getDifficulty());
            dto.setIsSlow(h.getIsSlow());
            dto.setCategory(h.getCategory().getCode());

            dto.setCheckedToday(done);

            return dto;
        }).toList();
    }

    @PostMapping("/reshuffle")
    public ResponseEntity<?> reshuffle(@AuthenticationPrincipal UserPrincipal principal) {
        Long userId = principal.getId();

        List<UserHabitDTO> result = userHabitService.reshuffle(userId);

        try {
            dailyScoreService.calculateDailyScore(userId, LocalDate.now());
        } catch (Exception e) {
            System.err.println("Failed to recalculate daily score after reshuffle: " + e.getMessage());
        }

        return ResponseEntity.ok(result);
    }
}
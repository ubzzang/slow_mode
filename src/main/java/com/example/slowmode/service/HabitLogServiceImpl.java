package com.example.slowmode.service;

import com.example.slowmode.domain.HabitLog;
import com.example.slowmode.domain.UserHabit;
import com.example.slowmode.repository.HabitLogRepository;
import com.example.slowmode.repository.UserHabitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HabitLogServiceImpl implements HabitLogService {
    private final HabitLogRepository habitLogRepository;
    private final UserHabitRepository userHabitRepository;

    public void checkHabit(Long userHabitId) {
        UserHabit userHabit = userHabitRepository.findById(userHabitId)
                .orElseThrow(() -> new RuntimeException("UserHabit not found"));
        LocalDate today = LocalDate.now();
        boolean exists = habitLogRepository
                .existsByUserHabitIdAndDate(userHabitId, today);

        if (exists) {
            throw new RuntimeException("이미 오늘 체크됨!");
        }

        HabitLog log = HabitLog.builder()
                .userHabit(userHabit)
                .date(today)
                .done(true)
                .build();

        habitLogRepository.save(log);
    }

    public void checkHabitBatch(Long userId, List<Long> ids) {
        LocalDate today = LocalDate.now();

        for (Long id : ids) {
            UserHabit userHabit = userHabitRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("UserHabit not found"));

            // 유저 검증
            if (!userHabit.getUser().getId().equals(userId)) {
                throw new AccessDeniedException("다른 유저의 습관임!");
            }

            boolean exists = habitLogRepository.existsByUserHabitIdAndDate(id, today);
            if (exists) continue;

            HabitLog log = HabitLog.builder()
                    .userHabit(userHabit)
                    .date(today)
                    .done(true)
                    .build();

            habitLogRepository.save(log);
        }
    }



}

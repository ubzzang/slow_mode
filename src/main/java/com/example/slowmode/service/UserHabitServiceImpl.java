package com.example.slowmode.service;

import com.example.slowmode.domain.Habit;
import com.example.slowmode.domain.User;
import com.example.slowmode.domain.UserHabit;
import com.example.slowmode.dto.UserHabitDTO;
import com.example.slowmode.repository.HabitLogRepository;
import com.example.slowmode.repository.HabitRepository;
import com.example.slowmode.repository.UserHabitRepository;
import com.example.slowmode.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserHabitServiceImpl implements UserHabitService {

    private final HabitRepository habitRepository;
    private final UserHabitRepository userHabitRepository;
    private final HabitLogRepository habitLogRepository;
    private final UserRepository userRepository;

    @Override
    public void registerDefaultHabits(User user) {
        String[] categories = {"body", "food", "mind", "life"};

        for (String category : categories) {
            List<Habit> habits = habitRepository.findRandom2ByCategoryCode(category);

            if (habits.isEmpty()) {
                log.warn("⚠ No habits found for category: {}", category);
                continue;
            }

            for (Habit habit : habits) {
                UserHabit userHabit = UserHabit.builder()
                        .user(user)
                        .habit(habit)
                        .isActive(true)
                        .build();

                userHabitRepository.save(userHabit);
            }
        }
        log.info("✨ 랜덤 기본 습관 등록 완료 for userId={}", user.getId());
    }

    @Override
    public List<UserHabit> getUserHabits(Long userId) {
        return userHabitRepository.findByUserId(userId);
    }

    @Transactional
    public List<UserHabitDTO> reshuffle(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        userHabitRepository.deactivateByUserId(userId); // 과거 습관 비활성화
        registerDefaultHabits(user);                    // 새로운 습관 등록

        List<UserHabit> habits = userHabitRepository.findByUserId(userId);

        return habits.stream()
                .map(UserHabitDTO::from)
                .toList();
    }


}

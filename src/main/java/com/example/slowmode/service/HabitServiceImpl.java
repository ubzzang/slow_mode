package com.example.slowmode.service;

import com.example.slowmode.domain.DailyScore;
import com.example.slowmode.domain.Habit;
import com.example.slowmode.domain.User;
import com.example.slowmode.dto.HabitDTO;
import com.example.slowmode.repository.DailyScoreRepository;
import com.example.slowmode.repository.HabitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HabitServiceImpl implements HabitService {

    private final HabitRepository habitRepository;
    private final DailyScoreRepository dailyScoreRepository;
    private final DailyScoreService dailyScoreService;

    @Override
    public List<HabitDTO> getBadHabit() {
        return habitRepository.findByIsSlow(false)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }
    @Override
    @Transactional
    public void reportBadHabits(Long userId, List<Long> habitIds) {

        LocalDate today = LocalDate.now();

        DailyScore dailyScore = dailyScoreRepository
                .findByUser_IdAndScoreDate(userId, today)
                .orElseGet(() -> {
                    DailyScore ds = DailyScore.builder()
                            .user(User.builder().id(userId).build())
                            .scoreDate(today)
                            .bodyScore(0).foodScore(0).mindScore(0).lifeScore(0)
                            .bodyPenalty(0).foodPenalty(0).mindPenalty(0).lifePenalty(0)
                            .penaltyScore(0).totalScore(0)
                            .build();
                    return dailyScoreRepository.save(ds);
                });

        // 카테고리별 페널티 집계
        List<Habit> badHabits = habitRepository.findAllById(habitIds);

        int penaltyBody = 0, penaltyFood = 0, penaltyMind = 0, penaltyLife = 0;

        for (Habit habit : badHabits) {
            String category = habit.getCategory().getCode();
            int score = Math.abs(habit.getDefaultScore());

            switch (category) {
                case "body" -> penaltyBody += score;
                case "food" -> penaltyFood += score;
                case "mind" -> penaltyMind += score;
                case "life" -> penaltyLife += score;
            }
        }

        // ⭐ 카테고리별 페널티 누적 저장
        dailyScore.setBodyPenalty(
                Optional.ofNullable(dailyScore.getBodyPenalty()).orElse(0) + penaltyBody
        );
        dailyScore.setFoodPenalty(
                Optional.ofNullable(dailyScore.getFoodPenalty()).orElse(0) + penaltyFood
        );
        dailyScore.setMindPenalty(
                Optional.ofNullable(dailyScore.getMindPenalty()).orElse(0) + penaltyMind
        );
        dailyScore.setLifePenalty(
                Optional.ofNullable(dailyScore.getLifePenalty()).orElse(0) + penaltyLife
        );

        // 전체 페널티
        int totalPenalty = penaltyBody + penaltyFood + penaltyMind + penaltyLife;
        dailyScore.setPenaltyScore(
                Optional.ofNullable(dailyScore.getPenaltyScore()).orElse(0) + totalPenalty
        );

        dailyScoreRepository.save(dailyScore);

        // 재계산
        dailyScoreService.calculateDailyScore(userId, today);
    }
    @Override
    public List<Habit> getAll() {
        return habitRepository.findAll();
    }

    @Override
    public Habit create(Habit habit) {
        return habitRepository.save(habit);
    }

    @Override
    public Habit update(Long id, Habit habit) {
        Habit existing = habitRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Habit not found"));

        existing.setName(habit.getName());
        existing.setCategory(habit.getCategory());
        existing.setIsSlow(habit.getIsSlow());
        existing.setDefaultScore(habit.getDefaultScore());

        return habitRepository.save(existing);
    }

    @Override
    public void delete(Long id) {
        habitRepository.deleteById(id);
    }

    private HabitDTO toDto(Habit habit) {
        HabitDTO dto = new HabitDTO();
        dto.setId(habit.getId());
        dto.setCategoryId(habit.getCategory().getId());
        dto.setName(habit.getName());
        dto.setIsSlow(habit.getIsSlow());
        dto.setDefaultScore(habit.getDefaultScore());
        dto.setIconKey(habit.getIconKey());
        dto.setDifficulty(habit.getDifficulty());
        dto.setCreatedAt(String.valueOf(habit.getCreatedAt()));
        dto.setCategory(habit.getCategory().getCode());
        return dto;
    }
}

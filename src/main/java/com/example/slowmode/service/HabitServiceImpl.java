package com.example.slowmode.service;
import com.example.slowmode.domain.DailyScore;
import com.example.slowmode.domain.Habit;
import com.example.slowmode.domain.User;
import com.example.slowmode.dto.HabitDTO;
import com.example.slowmode.repository.DailyScoreRepository;
import com.example.slowmode.repository.HabitRepository;
import com.example.slowmode.service.HabitService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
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
        // 오늘 점수 가져오기
        DailyScore dailyScore = dailyScoreRepository
                .findByUser_IdAndScoreDate(userId, LocalDate.now())
                .orElseGet(() -> DailyScore.builder()
                        .user(User.builder().id(userId).build())
                        .scoreDate(LocalDate.now())
                        .bodyScore(0)
                        .foodScore(0)
                        .mindScore(0)
                        .lifeScore(0)
                        .penaltyScore(0)
                        .totalScore(0)
                        .build()
                );
        // 선택된 습관마다 점수 차감
        for (Long habitId : habitIds) {
            Habit habit = habitRepository.findById(habitId)
                    .orElseThrow(() -> new RuntimeException("Habit not found"));
            String category = habit.getCategory().getCode(); // body/food/mind/life
            reduceCategoryScore(dailyScore, category);
        }
        // totalScore 다시 계산
        int total = dailyScore.getBodyScore()
                + dailyScore.getFoodScore()
                + dailyScore.getMindScore()
                + dailyScore.getLifeScore()
                + dailyScore.getPenaltyScore();
        dailyScore.setTotalScore(total);
        dailyScoreRepository.save(dailyScore);
    }
    private void reduceCategoryScore(DailyScore score, String code) {
        int penalty = 10;
        switch (code) {
            case "body" -> score.setBodyScore(score.getBodyScore() - penalty);
            case "food" -> score.setFoodScore(score.getFoodScore() - penalty);
            case "mind" -> score.setMindScore(score.getMindScore() - penalty);
            case "life" -> score.setLifeScore(score.getLifeScore() - penalty);
        }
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
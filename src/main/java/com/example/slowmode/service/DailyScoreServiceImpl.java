package com.example.slowmode.service;

import com.example.slowmode.domain.DailyScore;
import com.example.slowmode.domain.HabitLog;
import com.example.slowmode.domain.User;
import com.example.slowmode.domain.UserHabit;
import com.example.slowmode.repository.DailyScoreRepository;
import com.example.slowmode.repository.HabitLogRepository;
import com.example.slowmode.repository.UserHabitRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DailyScoreServiceImpl implements DailyScoreService {

    private final DailyScoreRepository dailyScoreRepository;
    private final HabitLogRepository habitLogRepository;
    private final UserHabitRepository userHabitRepository;

    @Override
    @Transactional
    public void calculateDailyScore(Long userId, LocalDate date) {

        DailyScore dailyScore = dailyScoreRepository
                .findByUser_IdAndScoreDate(userId, date)
                .orElseGet(() -> {
                    DailyScore ds = DailyScore.builder()
                            .user(User.builder().id(userId).build())
                            .scoreDate(date)
                            .bodyScore(0).foodScore(0).mindScore(0).lifeScore(0)
                            .bodyPenalty(0).foodPenalty(0).mindPenalty(0).lifePenalty(0)
                            .penaltyScore(0).totalScore(0)
                            .build();
                    return dailyScoreRepository.save(ds);
                });

        // ⭐ 카테고리별 페널티 백업
        int bodyPenalty = Optional.ofNullable(dailyScore.getBodyPenalty()).orElse(0);
        int foodPenalty = Optional.ofNullable(dailyScore.getFoodPenalty()).orElse(0);
        int mindPenalty = Optional.ofNullable(dailyScore.getMindPenalty()).orElse(0);
        int lifePenalty = Optional.ofNullable(dailyScore.getLifePenalty()).orElse(0);

        // ⭐ 1) 오늘 활성화된 습관 조회 (isActive = true)
        List<UserHabit> activeHabits = userHabitRepository.findByUserIdAndIsActive(userId, true);

        // ⭐ 2) 오늘 완료한 습관 로그 조회
        List<HabitLog> logs = habitLogRepository.findByUserHabit_UserIdAndDate(userId, date);

        // ⭐ 3) 카테고리별 획득 점수 계산
        int earnedBody = 0, earnedFood = 0, earnedMind = 0, earnedLife = 0;

        for (HabitLog log : logs) {
            // 비활성 습관의 로그는 제외
            if (!log.getUserHabit().getIsActive()) continue;

            String cat = log.getUserHabit().getHabit().getCategory().getCode();
            int score = log.getUserHabit().getHabit().getDefaultScore();

            switch (cat) {
                case "body" -> earnedBody += score;
                case "food" -> earnedFood += score;
                case "mind" -> earnedMind += score;
                case "life" -> earnedLife += score;
            }
        }

        // ⭐ 4) 오늘 활성화된 습관 기준 최대 점수 계산
        int maxBody = 0, maxFood = 0, maxMind = 0, maxLife = 0;

        for (UserHabit uh : activeHabits) {
            String cat = uh.getHabit().getCategory().getCode();
            int score = uh.getHabit().getDefaultScore();

            switch (cat) {
                case "body" -> maxBody += score;
                case "food" -> maxFood += score;
                case "mind" -> maxMind += score;
                case "life" -> maxLife += score;
            }
        }

        // ⭐ 5) 카테고리별 달성률 계산 (0~100)
        int bodyPercent = toPercent(earnedBody, maxBody);
        int foodPercent = toPercent(earnedFood, maxFood);
        int mindPercent = toPercent(earnedMind, maxMind);
        int lifePercent = toPercent(earnedLife, maxLife);

        // ⭐ 6) 페널티 적용 (달성률 - 페널티)
        dailyScore.setBodyScore(Math.max(0, bodyPercent - bodyPenalty));
        dailyScore.setFoodScore(Math.max(0, foodPercent - foodPenalty));
        dailyScore.setMindScore(Math.max(0, mindPercent - mindPenalty));
        dailyScore.setLifeScore(Math.max(0, lifePercent - lifePenalty));

        // ⭐ 7) 페널티 유지
        dailyScore.setBodyPenalty(bodyPenalty);
        dailyScore.setFoodPenalty(foodPenalty);
        dailyScore.setMindPenalty(mindPenalty);
        dailyScore.setLifePenalty(lifePenalty);
        dailyScore.setPenaltyScore(bodyPenalty + foodPenalty + mindPenalty + lifePenalty);

        // ⭐ 8) totalScore (0~400)
        int total = dailyScore.getBodyScore() + dailyScore.getFoodScore() +
                dailyScore.getMindScore() + dailyScore.getLifeScore();

        dailyScore.setTotalScore(Math.max(0, total));

        dailyScoreRepository.save(dailyScore);
    }

    private int toPercent(int earned, int max) {
        if (max <= 0) return 0;
        return (int) Math.round(earned * 100.0 / max);
    }

    @Override
    public DailyScore getDailyScore(Long userId, LocalDate date) {
        return dailyScoreRepository
                .findByUser_IdAndScoreDate(userId, date)
                .orElseGet(() -> dailyScoreRepository.save(
                        DailyScore.builder()
                                .user(User.builder().id(userId).build())
                                .scoreDate(date)
                                .bodyScore(0)
                                .foodScore(0)
                                .mindScore(0)
                                .lifeScore(0)
                                .penaltyScore(0)
                                .totalScore(0)
                                .build()
                ));
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public Map<LocalDate, Integer> getMonthlyProgress(Long userId, int year, int month) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());

        List<DailyScore> dailyScores =
                dailyScoreRepository.findAllByUser_IdAndScoreDateBetween(userId, start, end);

        Map<LocalDate, Integer> result = new HashMap<>();

        for (DailyScore ds : dailyScores) {
            // totalScore(0~400)를 백분율(0~100)로 변환
            int progress = (int) Math.round((double) ds.getTotalScore() / 400.0 * 100);
            progress = Math.max(0, Math.min(100, progress));
            result.put(ds.getScoreDate(), progress);
        }

        return result;
    }

    @Transactional
    public void applyPenalty(Long userId, String category, int penalty) {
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

        switch (category) {
            case "body" -> dailyScore.setBodyScore(Math.max(0, dailyScore.getBodyScore() - penalty));
            case "food" -> dailyScore.setFoodScore(Math.max(0, dailyScore.getFoodScore() - penalty));
            case "mind" -> dailyScore.setMindScore(Math.max(0, dailyScore.getMindScore() - penalty));
            case "life" -> dailyScore.setLifeScore(Math.max(0, dailyScore.getLifeScore() - penalty));
        }

        dailyScoreRepository.save(dailyScore);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public Map<String, Object> getMonthlyAverage(Long userId, int year, int month) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());

        List<DailyScore> list = dailyScoreRepository
                .findAllByUser_IdAndScoreDateBetween(userId, start, end);

        if (list.isEmpty()) {
            return Map.of(
                    "monthlyAverage", 0,
                    "categoryAverage", Map.of(
                            "body", 0, "food", 0, "mind", 0, "life", 0
                    ),
                    "dailyProgress", Map.of()
            );
        }

        // 전체 평균(totalScore: 0~400) → 백분율로 변환
        int monthlyAvgRaw = (int) list.stream()
                .mapToInt(DailyScore::getTotalScore)
                .average()
                .orElse(0);
        int monthlyAvg = (int) Math.round(monthlyAvgRaw / 400.0 * 100);

        // 카테고리 평균 (이미 0~100)
        int bodyAvg = (int) Math.round(list.stream().mapToInt(DailyScore::getBodyScore).average().orElse(0));
        int foodAvg = (int) Math.round(list.stream().mapToInt(DailyScore::getFoodScore).average().orElse(0));
        int mindAvg = (int) Math.round(list.stream().mapToInt(DailyScore::getMindScore).average().orElse(0));
        int lifeAvg = (int) Math.round(list.stream().mapToInt(DailyScore::getLifeScore).average().orElse(0));

        Map<LocalDate, Integer> progress = getMonthlyProgress(userId, year, month);

        return Map.of(
                "monthlyAverage", monthlyAvg,
                "categoryAverage", Map.of(
                        "body", bodyAvg,
                        "food", foodAvg,
                        "mind", mindAvg,
                        "life", lifeAvg
                ),
                "dailyProgress", progress
        );
    }
}
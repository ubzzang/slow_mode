package com.example.slowmode.service;
import com.example.slowmode.domain.DailyScore;
import com.example.slowmode.domain.HabitLog;
import com.example.slowmode.domain.User;
import com.example.slowmode.repository.DailyScoreRepository;
import com.example.slowmode.repository.HabitLogRepository;
import com.example.slowmode.repository.UserHabitRepository;
import com.example.slowmode.service.DailyScoreService;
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
                .orElseGet(() -> DailyScore.builder()
                        .user(User.builder().id(userId).build())
                        .scoreDate(date)
                        .penaltyScore(0)
                        .build()
                );

        // 🔥 오늘 HabitLog 조회
        List<HabitLog> logs = habitLogRepository.findByUserHabit_UserIdAndDate(userId, date);

        // 🔥 카테고리별 점수 초기화
        int goodBody = 0;
        int goodFood = 0;
        int goodMind = 0;
        int goodLife = 0;

        // 🔥 HabitLog 기준으로 점수 새로 계산
        for (HabitLog log : logs) {
            String cat = log.getUserHabit().getHabit().getCategory().getCode();
            int score = log.getUserHabit().getHabit().getDefaultScore();

            switch (cat) {
                case "body" -> goodBody += score;
                case "food" -> goodFood += score;
                case "mind" -> goodMind += score;
                case "life" -> goodLife += score;
            }
        }

        // 🔥 점수 덮어쓰기
        dailyScore.setBodyScore(goodBody);
        dailyScore.setFoodScore(goodFood);
        dailyScore.setMindScore(goodMind);
        dailyScore.setLifeScore(goodLife);

        int penalty = Optional.ofNullable(dailyScore.getPenaltyScore()).orElse(0);

        // 🔥 total 재계산
        dailyScore.setTotalScore(goodBody + goodFood + goodMind + goodLife + penalty);

        dailyScoreRepository.save(dailyScore);
    }

    /** ✔ 좋은 습관 점수는 기존 점수에 더하는 방식으로 수정 */
    private void addPositiveScores(DailyScore ds, List<HabitLog> logs) {

        int goodBody = logs.stream()
                .filter(log -> log.getUserHabit().getHabit().getCategory().getCode().equals("body"))
                .mapToInt(log -> log.getUserHabit().getHabit().getDefaultScore())
                .sum();

        int goodFood = logs.stream()
                .filter(log -> log.getUserHabit().getHabit().getCategory().getCode().equals("food"))
                .mapToInt(log -> log.getUserHabit().getHabit().getDefaultScore())
                .sum();

        int goodMind = logs.stream()
                .filter(log -> log.getUserHabit().getHabit().getCategory().getCode().equals("mind"))
                .mapToInt(log -> log.getUserHabit().getHabit().getDefaultScore())
                .sum();

        int goodLife = logs.stream()
                .filter(log -> log.getUserHabit().getHabit().getCategory().getCode().equals("life"))
                .mapToInt(log -> log.getUserHabit().getHabit().getDefaultScore())
                .sum();


        // ⬇ 기존 점수 유지 + 오늘 좋은습관 점수 추가 (누적 방식)
        ds.setBodyScore( Optional.ofNullable(ds.getBodyScore()).orElse(0) + goodBody );
        ds.setFoodScore( Optional.ofNullable(ds.getFoodScore()).orElse(0) + goodFood );
        ds.setMindScore( Optional.ofNullable(ds.getMindScore()).orElse(0) + goodMind );
        ds.setLifeScore( Optional.ofNullable(ds.getLifeScore()).orElse(0) + goodLife );
    }


    /** ✔ 월간 달성률 계산 */
    @Override
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public Map<LocalDate, Integer> getMonthlyProgress(Long userId, int year, int month) {

        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());

        List<DailyScore> dailyScores =
                dailyScoreRepository.findAllByUser_IdAndScoreDateBetween(userId, start, end);

        Integer totalPossibleScore =
                userHabitRepository.findTotalDefaultScoreByUserId(userId);

        if (totalPossibleScore == null || totalPossibleScore == 0) {
            totalPossibleScore = 1;
        }

        Map<LocalDate, Integer> result = new HashMap<>();

        for (DailyScore ds : dailyScores) {
            int progress = calculateProgress(ds, totalPossibleScore);
            result.put(ds.getScoreDate(), progress);
        }

        return result;
    }

    private int calculateProgress(DailyScore ds, int totalPossibleScore) {
        int progress = (int) Math.round((double) ds.getTotalScore() / totalPossibleScore * 100);
        return Math.max(0, progress);
    }


    /** ✔ 나쁜 습관 클릭 → 점수 차감 누적 */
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
            case "body" -> dailyScore.setBodyScore(dailyScore.getBodyScore() - penalty);
            case "food" -> dailyScore.setFoodScore(dailyScore.getFoodScore() - penalty);
            case "mind" -> dailyScore.setMindScore(dailyScore.getMindScore() - penalty);
            case "life" -> dailyScore.setLifeScore(dailyScore.getLifeScore() - penalty);
        }

        dailyScoreRepository.save(dailyScore);
    }

    @Override
    public DailyScore getDailyScore(Long userId, LocalDate date) {
        return dailyScoreRepository
                .findByUser_IdAndScoreDate(userId, date)
                .orElseGet(() -> DailyScore.builder()
                        .user(User.builder().id(userId).build())
                        .scoreDate(date)
                        .bodyScore(0)
                        .foodScore(0)
                        .mindScore(0)
                        .lifeScore(0)
                        .penaltyScore(0)
                        .totalScore(0)
                        .build()
                );
    }

}

package com.example.slowmode.service;

import com.example.slowmode.domain.HabitLog;
import com.example.slowmode.domain.UserHabit;
import com.example.slowmode.repository.HabitLogRepository;
import com.example.slowmode.repository.UserHabitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HabitLogServiceImpl implements HabitLogService {
    private final HabitLogRepository habitLogRepository;
    private final UserHabitRepository userHabitRepository;
    private final DailyScoreService dailyScoreService;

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
            //dailyScoreService.calculateDailyScore(userId, today);
        }
    }
    @Override
    public List<Map<String, Object>> getTop3Habits(Long userId, int year, int month) {

        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());

        List<Object[]> result = habitLogRepository.findTopHabits(userId, start, end);

        return result.stream()
                .limit(3)
                .map(r -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("title", (String) r[0]);      // habitName
                    map.put("category", (String) r[1]);
                    map.put("iconKey", r[2]);// category
                    map.put("count", ((Long) r[3]).intValue()); // 수행 횟수
                    return map;
                })
                .collect(Collectors.toList());
    }
    @Override
    public List<Map<String, Object>> getMonthlyTaskDetails(Long userId, int year, int month) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());

        List<Object[]> rows = habitLogRepository.findMonthlyTaskDetails(userId, start, end);

        Map<Long, Map<String, Object>> grouped = new HashMap<>();

        for (Object[] r : rows) {
            Long habitId = (Long) r[0];
            String title = (String) r[1];
            String iconKey = (String) r[2];
            String category = (String) r[3];
            LocalDate date = (LocalDate) r[4];

            grouped.putIfAbsent(habitId, new HashMap<>());
            Map<String, Object> map = grouped.get(habitId);

            map.put("habitId", habitId);
            map.put("title", title);
            map.put("iconKey", iconKey);
            map.put("category", category);

            List<LocalDate> list = (List<LocalDate>) map.getOrDefault("checkedDates", new java.util.ArrayList<>());
            list.add(date);
            map.put("checkedDates", list);
        }

        return grouped.values().stream()
                .peek(m -> m.put("monthCount", ((List)m.get("checkedDates")).size()))
                .collect(Collectors.toList());
    }


}

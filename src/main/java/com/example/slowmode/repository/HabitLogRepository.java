package com.example.slowmode.repository;

import com.example.slowmode.domain.HabitLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface HabitLogRepository extends JpaRepository<HabitLog,Long> {
    boolean existsByUserHabitIdAndDate(Long userHabitId, LocalDate date);
    List<HabitLog> findByUserHabit_UserIdAndDate(Long userId, LocalDate date);

    @Query("SELECT SUM(uh.habit.defaultScore) FROM UserHabit uh WHERE uh.user.id = :userId")
    Integer findTotalDefaultScoreByUserId(Long userId);

    @Query("""
    SELECT 
        h.name AS habitName,
        c.code AS category,
        h.iconKey AS iconKey,
        COUNT(hl) AS cnt
    FROM HabitLog hl
    LEFT JOIN hl.userHabit uh
    LEFT JOIN uh.habit h
    LEFT JOIN h.category c
    WHERE uh.user.id = :userId
      AND hl.date BETWEEN :start AND :end
      AND hl.done = true
    GROUP BY h.name, c.code, h.iconKey
    ORDER BY cnt DESC
""")
    List<Object[]> findTopHabits(Long userId, LocalDate start, LocalDate end);

    @Query("SELECT h.name, h.iconKey, COUNT(hl) " +
            "FROM HabitLog hl " +
            "JOIN hl.userHabit uh " +
            "JOIN uh.habit h " +
            "WHERE uh.user.id = :userId " +
            "AND hl.date BETWEEN :start AND :end " +
            "GROUP BY h.id, h.name, h.iconKey " +
            "ORDER BY COUNT(hl) DESC")
    List<Object[]> findMonthlyTasks(@Param("userId") Long userId,
                                    @Param("start") LocalDate start,
                                    @Param("end") LocalDate end);

    @Query("""
    SELECT 
        uh.habit.id,
        uh.habit.name,
        uh.habit.iconKey,
        h.category.code,  
        hl.date           
    FROM HabitLog hl
    JOIN hl.userHabit uh
    JOIN uh.habit h
    WHERE uh.user.id = :userId
      AND hl.date BETWEEN :start AND :end
      AND hl.done = true
    ORDER BY uh.habit.id, hl.date
""")
    List<Object[]> findMonthlyTaskDetails(Long userId, LocalDate start, LocalDate end);


}

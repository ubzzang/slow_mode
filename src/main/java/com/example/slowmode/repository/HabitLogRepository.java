package com.example.slowmode.repository;

import com.example.slowmode.domain.HabitLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface HabitLogRepository extends JpaRepository<HabitLog,Long> {
    boolean existsByUserHabitIdAndDate(Long userHabitId, LocalDate date);
    List<HabitLog> findByUserHabit_UserIdAndDate(Long userId, LocalDate date);

    @Query("SELECT SUM(uh.habit.defaultScore) FROM UserHabit uh WHERE uh.user.id = :userId")
    Integer findTotalDefaultScoreByUserId(Long userId);

}

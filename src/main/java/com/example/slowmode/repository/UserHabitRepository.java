package com.example.slowmode.repository;

import com.example.slowmode.domain.UserHabit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserHabitRepository extends JpaRepository<UserHabit, Long> {

    @Query("SELECT uh FROM UserHabit uh " +
            "JOIN FETCH uh.habit h " +
            "JOIN FETCH h.category c " +
            "WHERE uh.user.id = :userId AND uh.isActive = true")
    List<UserHabit> findByUserId(@Param("userId") Long userId);


    @Query("SELECT COALESCE(SUM(uh.habit.defaultScore), 0) " +
            "FROM UserHabit uh WHERE uh.user.id = :userId")
    Integer findTotalDefaultScoreByUserId(@Param("userId") Long userId);

    Optional<UserHabit> findByUserIdAndHabitId(Long userId, Long habitId);

    @Modifying
    @Transactional
    @Query("UPDATE UserHabit uh SET uh.isActive = false WHERE uh.user.id = :userId")
    void deactivateByUserId(Long userId);

    @Query("SELECT COALESCE(SUM(uh.habit.defaultScore), 0) " +
            "FROM UserHabit uh " +
            "WHERE uh.user.id = :userId " +
            "AND uh.habit.category.code = :category")
    Integer findMaxScoreByUserIdAndCategory(Long userId, String category);
    List<UserHabit> findByUserIdAndIsActive(Long userId, Boolean isActive);
    @Modifying
    @Transactional
    void deleteByUserId(Long userId);
}

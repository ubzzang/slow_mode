package com.example.slowmode.repository;

import com.example.slowmode.domain.DailyScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DailyScoreRepository extends JpaRepository<DailyScore, Long> {
    boolean existsByUser_IdAndScoreDate(Long userId, LocalDate date);

    Optional<DailyScore> findByUser_IdAndScoreDate(Long userId, LocalDate date);

    List<DailyScore> findAllByUser_IdAndScoreDateBetween(
            Long userId,
            LocalDate start,
            LocalDate end
    );

}

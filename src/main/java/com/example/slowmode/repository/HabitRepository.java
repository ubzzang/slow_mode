package com.example.slowmode.repository;

import com.example.slowmode.domain.Habit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HabitRepository extends JpaRepository<Habit,Long> {
    List<Habit> findByCategoryAndDifficulty(String category, String difficulty);
    @Query(value = "SELECT h.* FROM habit h JOIN category c ON h.category_id = c.id WHERE c.code = :code AND h.is_slow = true ORDER BY RAND()  LIMIT 2", nativeQuery = true)
    List<Habit> findRandom2ByCategoryCode(String code);
    List<Habit> findByIsSlow(boolean isSlow);

}

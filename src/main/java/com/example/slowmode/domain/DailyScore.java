package com.example.slowmode.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "daily_score")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailyScore {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "score_date", nullable = false)
    private LocalDate scoreDate;

    @Column(name = "body_score", nullable = false)
    private Integer bodyScore;

    @Column(name = "food_score", nullable = false)
    private Integer foodScore;

    @Column(name = "mind_score", nullable = false)
    private Integer mindScore;

    @Column(name = "life_score", nullable = false)
    private Integer lifeScore;

//    @Column(columnDefinition = "TEXT")
//    private String summaryJson;

    @Column(name = "total_score", nullable = false)
    private Integer totalScore;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "penalty_score", nullable = false)
    private Integer penaltyScore;

}

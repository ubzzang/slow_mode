package com.example.slowmode.dto;

import jakarta.persistence.Column;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DailyScoreDTO {
    private Long id;
    private Long userId;
    private String scoreDate;

    private Integer bodyScore;
    private Integer foodScore;
    private Integer mindScore;
    private Integer lifeScore;
    private Integer totalScore;

    private String summaryJson;
    private String createdAt;

    private Integer penaltyScore;

}

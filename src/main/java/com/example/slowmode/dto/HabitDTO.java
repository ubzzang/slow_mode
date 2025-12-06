package com.example.slowmode.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class HabitDTO {
    private Long id;
    private Long categoryId;
    private String name;
    private Boolean isSlow;
    private Integer defaultScore;
    //private Boolean isDefault;
    private String iconKey;
    private String difficulty;
    private String createdAt;
    private String category;
}

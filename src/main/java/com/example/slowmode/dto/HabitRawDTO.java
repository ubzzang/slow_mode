package com.example.slowmode.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class HabitRawDTO {
    private String category;     // "body", "food", ...
    private String name;
    private Boolean isSlow;
    private String difficulty;
    private Integer defaultScore;
    private String iconKey;
}

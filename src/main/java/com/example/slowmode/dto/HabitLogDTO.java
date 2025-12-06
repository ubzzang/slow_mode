package com.example.slowmode.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class HabitLogDTO {
    private Long id;
    private Long userHabitId;
    private String date;
    private Boolean done;
    private String createdAt;
}

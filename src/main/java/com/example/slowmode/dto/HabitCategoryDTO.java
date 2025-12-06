package com.example.slowmode.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class HabitCategoryDTO {
    private String id;          // "body"
    private String label_ko;    // "몸"
    private String label_en;    // "Body"
    private List<HabitRawDTO> data; // 실제 습관들
}

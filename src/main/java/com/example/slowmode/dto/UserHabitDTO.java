package com.example.slowmode.dto;

import com.example.slowmode.domain.UserHabit;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserHabitDTO {
    private Long id;
    private Long userId;
    private Long habitId;
    private Boolean isActive;
    private String createdAt;
    private String name;
    private String iconKey;
    private String difficulty;
    private Boolean isSlow;
    private String category;
    private boolean checkedToday;

    public static UserHabitDTO from(UserHabit uh) {
        UserHabitDTO dto = new UserHabitDTO();
        dto.setId(uh.getId());
        dto.setUserId(uh.getUser().getId());
        dto.setHabitId(uh.getHabit().getId());
        dto.setIsActive(uh.getIsActive());
        dto.setCreatedAt(
                uh.getCreatedAt() != null ? uh.getCreatedAt().toString() : null
        );

        // Habit 정보
        dto.setName(uh.getHabit().getName());
        dto.setIconKey(uh.getHabit().getIconKey());
        dto.setDifficulty(uh.getHabit().getDifficulty());
        dto.setIsSlow(uh.getHabit().getIsSlow());
        dto.setCategory(uh.getHabit().getCategory().getCode());

        // reshuffle 직후에는 아직 오늘 체크한 기록 없으니까 false
        dto.setCheckedToday(false);

        return dto;
    }
}

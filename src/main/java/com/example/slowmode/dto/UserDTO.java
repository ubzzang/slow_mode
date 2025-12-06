package com.example.slowmode.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserDTO {
    private Long id;
    private String username;
    private String name;
    private String role;
    private int level;
    private String createTime;
}

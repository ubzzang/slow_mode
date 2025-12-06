package com.example.slowmode.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "habit")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Habit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 카테고리 FK
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="category_id", nullable=false)
    private Category category;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "is_slow", nullable = false)
    private Boolean isSlow;

    @Column(name = "default_score", nullable = false)
    private Integer defaultScore;

    // 기본 습관인지 ..
//    @Column(name = "is_default", nullable = false)
//    private Boolean isDefault;

    @Column(name = "icon_key", nullable = false, length = 50)
    private String iconKey;

    @Column(nullable = false)
    private String difficulty;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}

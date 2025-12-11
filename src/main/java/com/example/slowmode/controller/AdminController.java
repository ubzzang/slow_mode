package com.example.slowmode.controller;

import com.example.slowmode.domain.Category;
import com.example.slowmode.domain.Habit;
import com.example.slowmode.dto.HabitDTO;
import com.example.slowmode.repository.CategoryRepository;
import com.example.slowmode.repository.HabitRepository;
import com.example.slowmode.service.HabitService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final CategoryRepository categoryRepository;
    private final HabitRepository habitRepository;

    @GetMapping
    public List<Habit> getAll() {
        return habitRepository.findAll();
    }

    @PostMapping
    public Habit createHabit(@RequestBody HabitDTO dto) {

        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        Habit habit = Habit.builder()
                .category(category)
                .name(dto.getName())
                .defaultScore(dto.getDefaultScore())
                .isSlow(dto.getIsSlow())
                .difficulty(dto.getDifficulty())
                .iconKey(dto.getIconKey())
                .build();

        return habitRepository.save(habit);
    }

    @PutMapping("/{id}")
    public Habit updateHabit(@PathVariable Long id, @RequestBody HabitDTO dto) {

        Habit habit = habitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Habit not found"));

        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        habit.setCategory(category);
        habit.setName(dto.getName());
        habit.setDefaultScore(dto.getDefaultScore());
        habit.setIsSlow(dto.getIsSlow());
        habit.setDifficulty(dto.getDifficulty());
        habit.setIconKey(dto.getIconKey());

        return habitRepository.save(habit);
    }

    @DeleteMapping("/{id}")
    public void deleteHabit(@PathVariable Long id) {
        habitRepository.deleteById(id);
    }
}


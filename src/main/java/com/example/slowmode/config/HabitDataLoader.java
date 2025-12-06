package com.example.slowmode.config;

import com.example.slowmode.domain.Category;
import com.example.slowmode.domain.Habit;
import com.example.slowmode.dto.HabitCategoryDTO;
import com.example.slowmode.dto.HabitRawDTO;
import com.example.slowmode.repository.CategoryRepository;
import com.example.slowmode.repository.HabitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class HabitDataLoader implements CommandLineRunner {

    private final HabitRepository habitRepository;
    private final CategoryRepository categoryRepository;

    @Override
    public void run(String... args) throws Exception {

        if (habitRepository.count() > 0) {
            System.out.println("🌱 Habit already exists. Skip loading.");
            return;
        }

        ObjectMapper mapper = new ObjectMapper();

        String[] files = {
                "/habits/bodyHabits.json",
                "/habits/foodHabits.json",
                "/habits/mindHabits.json",
                "/habits/lifeHabits.json"
        };

        List<Habit> allHabits = new ArrayList<>();

        for (String file : files) {
            InputStream inputStream = getClass().getResourceAsStream(file);

            if (inputStream == null) {
                System.out.println("⚠ 파일 못찾음: " + file);
                continue;
            }

            // ✔ JSON 전체를 CategoryDTO로 읽어야 함!
            HabitCategoryDTO categoryDTO = mapper.readValue(
                    inputStream,
                    HabitCategoryDTO.class
            );

            // ✔ code로 카테고리 찾기
            Category category = categoryRepository.findByCode(categoryDTO.getId())
                    .orElseThrow(() ->
                            new RuntimeException("❌ Category not found: " + categoryDTO.getId())
                    );

            // ✔ data 내부의 리스트를 Habit으로 변환
            for (HabitRawDTO raw : categoryDTO.getData()) {

                Habit h = Habit.builder()
                        .category(category)
                        .name(raw.getName())
                        .isSlow(raw.getIsSlow())
                        .difficulty(raw.getDifficulty())
                        .defaultScore(raw.getDefaultScore())
                        .iconKey(raw.getIconKey())
                        .build();

                allHabits.add(h);
            }
        }

        habitRepository.saveAll(allHabits);
        System.out.println("🌿 Habit Seed Data Loaded! 총 개수: " + allHabits.size());
    }
}

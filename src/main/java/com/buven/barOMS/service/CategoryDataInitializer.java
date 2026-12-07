package com.buven.barOMS.service;

import com.buven.barOMS.entity.Category;
import com.buven.barOMS.repository.CategoryRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class CategoryDataInitializer implements ApplicationRunner {
    private final CategoryRepository categoryRepository;

    public CategoryDataInitializer(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        List<SeedCategory> defaults = List.of(
                new SeedCategory("BEER", "Beer", "#B7791F"),
                new SeedCategory("WINE", "Wine", "#7C3AED"),
                new SeedCategory("CHAMPAGNE", "Champagne", "#A53036"),
                new SeedCategory("COCKTAILS", "Cocktails", "#DB2777"),
                new SeedCategory("MIXERS", "Mixers", "#036985"),
                new SeedCategory("SPIRITS", "Spirits", "#2563EB")
        );

        for (SeedCategory seed : defaults) {
            if (categoryRepository.existsById(seed.id())) {
                continue;
            }
            Category category = new Category();
            category.setId(seed.id());
            category.setName(seed.name());
            category.setColor(seed.color());
            category.setActive(true);
            category.normalizeName();
            categoryRepository.save(category);
        }
    }

    private record SeedCategory(String id, String name, String color) {
    }
}

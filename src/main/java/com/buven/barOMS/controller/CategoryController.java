package com.buven.barOMS.controller;

import com.buven.barOMS.dto.CategoryRequest;
import com.buven.barOMS.dto.CategoryResponse;
import com.buven.barOMS.dto.CategoryUpdateRequest;
import com.buven.barOMS.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/categories")
public class CategoryController {
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse createCategory(@Valid @RequestBody CategoryRequest request) {
        return categoryService.createCategory(request);
    }

    @GetMapping
    public List<CategoryResponse> getCategories() {
        return categoryService.getCategories();
    }

    @GetMapping("/{id}")
    public CategoryResponse getCategory(@PathVariable String id) {
        return categoryService.getCategory(id);
    }

    @PatchMapping("/{id}")
    public CategoryResponse updateCategory(
            @PathVariable String id,
            @Valid @RequestBody CategoryUpdateRequest request
    ) {
        return categoryService.updateCategory(id, request);
    }
}

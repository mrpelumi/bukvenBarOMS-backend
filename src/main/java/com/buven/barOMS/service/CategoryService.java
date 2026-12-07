package com.buven.barOMS.service;

import com.buven.barOMS.dto.CategoryRequest;
import com.buven.barOMS.dto.CategoryResponse;
import com.buven.barOMS.dto.CategoryUpdateRequest;
import com.buven.barOMS.entity.Category;
import com.buven.barOMS.repository.CategoryRepository;
import com.buven.barOMS.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        String normalizedName = normalize(request.name());
        if (categoryRepository.existsByNormalizedName(normalizedName)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Category name already exists.");
        }

        Category category = new Category();
        category.setId(UUID.randomUUID().toString());
        category.setName(request.name().trim());
        category.setColor(request.color().toUpperCase(Locale.ROOT));
        category.setActive(true);
        return toResponse(categoryRepository.save(category));
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getCategories() {
        return categoryRepository.findAllByOrderByNameAsc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse getCategory(String id) {
        return toResponse(findCategory(id));
    }

    @Transactional
    public CategoryResponse updateCategory(String id, CategoryUpdateRequest request) {
        Category category = findCategoryForUpdate(id);

        if (request.name() != null) {
            String normalizedName = normalize(request.name());
            if (categoryRepository.existsByNormalizedNameAndIdNot(normalizedName, id)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Category name already exists.");
            }
            category.setName(request.name().trim());
            category.normalizeName();
        }

        if (request.color() != null) {
            category.setColor(request.color().toUpperCase(Locale.ROOT));
        }

        if (Boolean.FALSE.equals(request.active()) && !Boolean.FALSE.equals(category.getActive())
                && productRepository.countByCategory_Id(id) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A category cannot be disabled while products are assigned to it."
            );
        }

        if (request.active() != null) {
            category.setActive(request.active());
        }

        return toResponse(categoryRepository.save(category));
    }

    @Transactional
    public Category requireActiveCategory(String value) {
        String trimmedValue = value.trim();
        Category category = categoryRepository.findByIdForUpdate(trimmedValue)
                .or(() -> categoryRepository.findByNameForUpdate(trimmedValue))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product category was not found."));

        if (!Boolean.TRUE.equals(category.getActive())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Disabled categories cannot be assigned to products.");
        }
        return category;
    }

    private Category findCategory(String id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found."));
    }

    private Category findCategoryForUpdate(String id) {
        return categoryRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found."));
    }

    private CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getColor(),
                category.getActive(),
                productRepository.countByCategory_Id(category.getId())
        );
    }

    private String normalize(String name) {
        return name.trim().toLowerCase(Locale.ROOT);
    }
}

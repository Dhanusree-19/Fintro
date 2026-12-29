package com.example.fintro.service;

import com.example.fintro.enums.CategoryType;
import com.example.fintro.model.Category;
import com.example.fintro.repository.CategoryRepository;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = Objects.requireNonNull(categoryRepository, "categoryRepository must not be null");
    }

    @Override
    @Transactional
    public Category createCategory(Category category) {
        Objects.requireNonNull(category, "category must not be null");
        if (category.getName() == null || category.getName().isBlank()) {
            throw new IllegalArgumentException("category name must not be blank");
        }
        Objects.requireNonNull(category.getCategoryType(), "categoryType must not be null");
        if (categoryRepository.existsByNameAndCategoryType(category.getName(), category.getCategoryType())) {
            throw new DuplicateCategoryException(category.getName(), category.getCategoryType());
        }
        return categoryRepository.save(category);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Category> getCategoriesByType(CategoryType categoryType) {
        Objects.requireNonNull(categoryType, "categoryType must not be null");
        return categoryRepository.findAllByCategoryType(categoryType);
    }

    @Override
    @Transactional(readOnly = true)
    public Category getCategoryById(Long id) {
        Objects.requireNonNull(id, "id must not be null");
        return categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));
    }

    public static class DuplicateCategoryException extends RuntimeException {
        public DuplicateCategoryException(String name, CategoryType categoryType) {
            super("A category named '" + name + "' already exists for type " + categoryType);
        }
    }

    public static class CategoryNotFoundException extends RuntimeException {
        public CategoryNotFoundException(Long id) {
            super("Category not found with id: " + id);
        }
    }
}

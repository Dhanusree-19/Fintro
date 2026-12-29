package com.example.fintro.service;

import com.example.fintro.enums.CategoryType;
import com.example.fintro.model.Category;
import java.util.List;

public interface CategoryService {

    Category createCategory(Category category);

    List<Category> getAllCategories();

    List<Category> getCategoriesByType(CategoryType categoryType);

    Category getCategoryById(Long id);
}

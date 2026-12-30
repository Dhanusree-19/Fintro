package com.example.fintro.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import com.example.fintro.enums.CategoryType;
import com.example.fintro.model.Category;
import com.example.fintro.repository.CategoryRepository;
import com.example.fintro.service.CategoryServiceImpl.CategoryNotFoundException;
import com.example.fintro.service.CategoryServiceImpl.DuplicateCategoryException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    @Test
    void createCategory_whenUniqueSavesAndReturnsCategory() {
        // Arrange
        Category category = category("Salary", CategoryType.INCOME);
        when(category.getName()).thenReturn("Salary");
        when(category.getCategoryType()).thenReturn(CategoryType.INCOME);
        when(categoryRepository.existsByNameAndCategoryType("Salary", CategoryType.INCOME)).thenReturn(false);
        when(categoryRepository.save(category)).thenReturn(category);

        // Act
        Category result = categoryService.createCategory(category);

        // Assert
        assertSame(category, result);
        verify(categoryRepository).existsByNameAndCategoryType("Salary", CategoryType.INCOME);
        verify(categoryRepository).save(category);
        verifyNoMoreInteractions(categoryRepository);
    }

    @Test
    void createCategory_whenDuplicateExistsThrowsDuplicateCategoryException() {
        // Arrange
        Category category = category("Salary", CategoryType.INCOME);
        when(category.getName()).thenReturn("Salary");
        when(category.getCategoryType()).thenReturn(CategoryType.INCOME);
        when(categoryRepository.existsByNameAndCategoryType("Salary", CategoryType.INCOME)).thenReturn(true);

        // Act
        DuplicateCategoryException exception = assertThrows(
                DuplicateCategoryException.class,
                () -> categoryService.createCategory(category));

        // Assert
        assertEquals("A category named 'Salary' already exists for type INCOME", exception.getMessage());
        verify(categoryRepository).existsByNameAndCategoryType("Salary", CategoryType.INCOME);
        verifyNoMoreInteractions(categoryRepository);
    }

    @Test
    void getAllCategoriesReturnsRepositoryResults() {
        // Arrange
        List<Category> expected = List.of(category("Salary", CategoryType.INCOME));
        when(categoryRepository.findAll()).thenReturn(expected);

        // Act
        List<Category> result = categoryService.getAllCategories();

        // Assert
        assertSame(expected, result);
        verify(categoryRepository).findAll();
        verifyNoMoreInteractions(categoryRepository);
    }

    @Test
    void getCategoriesByTypeReturnsMatchingRepositoryResults() {
        // Arrange
        List<Category> expected = List.of(category("Groceries", CategoryType.EXPENSE));
        when(categoryRepository.findAllByCategoryType(CategoryType.EXPENSE)).thenReturn(expected);

        // Act
        List<Category> result = categoryService.getCategoriesByType(CategoryType.EXPENSE);

        // Assert
        assertSame(expected, result);
        verify(categoryRepository).findAllByCategoryType(CategoryType.EXPENSE);
        verifyNoMoreInteractions(categoryRepository);
    }

    @Test
    void getCategoryById_whenFoundReturnsCategory() {
        // Arrange
        Category expected = category("Salary", CategoryType.INCOME);
        when(categoryRepository.findById(12L)).thenReturn(Optional.of(expected));

        // Act
        Category result = categoryService.getCategoryById(12L);

        // Assert
        assertSame(expected, result);
        verify(categoryRepository).findById(12L);
        verifyNoMoreInteractions(categoryRepository);
    }

    @Test
    void getCategoryById_whenMissingThrowsCategoryNotFoundException() {
        // Arrange
        when(categoryRepository.findById(404L)).thenReturn(Optional.empty());

        // Act
        CategoryNotFoundException exception = assertThrows(
                CategoryNotFoundException.class,
                () -> categoryService.getCategoryById(404L));

        // Assert
        assertEquals("Category not found with id: 404", exception.getMessage());
        verify(categoryRepository).findById(404L);
        verifyNoMoreInteractions(categoryRepository);
    }

    private static Category category(String name, CategoryType type) {
        return Mockito.mock(Category.class);
    }
}


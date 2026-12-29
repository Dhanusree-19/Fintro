package com.example.fintro.repository;

import com.example.fintro.enums.CategoryType;
import com.example.fintro.model.Category;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    Optional<Category> findByNameAndCategoryType(String name, CategoryType categoryType);

    boolean existsByNameAndCategoryType(String name, CategoryType categoryType);

    List<Category> findAllByCategoryType(CategoryType categoryType);
}
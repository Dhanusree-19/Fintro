package com.example.fintro.dto.response.category;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.fintro.enums.CategoryType;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class CategoryResponseTest {

    @Test
    void constructionStoresAndExposesExpectedValues() {
        LocalDateTime createdAt = LocalDateTime.of(2026, 12, 30, 12, 45);
        CategoryResponse response = new CategoryResponse(
                17L, "Salary", CategoryType.INCOME, createdAt);

        assertEquals(17L, response.id());
        assertEquals("Salary", response.name());
        assertEquals(CategoryType.INCOME, response.categoryType());
        assertEquals(createdAt, response.createdAt());
    }

    @Test
    void usesEntityFieldTypes() throws NoSuchMethodException {
        assertEquals(Long.class, CategoryResponse.class.getMethod("id").getReturnType());
        assertEquals(String.class, CategoryResponse.class.getMethod("name").getReturnType());
        assertEquals(CategoryType.class, CategoryResponse.class.getMethod("categoryType").getReturnType());
        assertEquals(LocalDateTime.class, CategoryResponse.class.getMethod("createdAt").getReturnType());
    }
}
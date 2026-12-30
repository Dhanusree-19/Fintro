package com.example.fintro.dto.request.category;

import com.example.fintro.enums.CategoryType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CategoryCreateRequest(
        @NotBlank(message = "Category name must not be blank")
        String name,
        @NotNull(message = "Category type must not be null")
        CategoryType categoryType) {
}
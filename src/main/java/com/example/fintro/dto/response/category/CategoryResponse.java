package com.example.fintro.dto.response.category;

import com.example.fintro.enums.CategoryType;
import java.time.LocalDateTime;

public record CategoryResponse(
        Long id,
        String name,
        CategoryType categoryType,
        LocalDateTime createdAt) {
}
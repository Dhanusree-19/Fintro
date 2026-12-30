package com.example.fintro.dto.response.savingsgoal;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record SavingsGoalResponse(
        Long id,
        String title,
        BigDecimal targetAmount,
        LocalDate targetDate,
        String description,
        Long userId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
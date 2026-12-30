package com.example.fintro.dto.request.savingsgoal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record SavingsGoalUpdateRequest(
        @NotBlank(message = "Savings goal title must not be blank")
        @Size(max = 150, message = "Savings goal title must not exceed 150 characters")
        String title,
        @NotNull(message = "Savings goal target amount must not be null")
        @Positive(message = "Savings goal target amount must be greater than zero")
        BigDecimal targetAmount,
        @NotNull(message = "Savings goal target date must not be null")
        LocalDate targetDate,
        @Size(max = 1000, message = "Savings goal description must not exceed 1000 characters")
        String description) {
}
package com.example.fintro.dto.response.savingsgoal;

import java.math.BigDecimal;

public record SavingsGoalProgressResponse(
        Long goalId,
        BigDecimal totalSaved,
        BigDecimal remainingAmount,
        BigDecimal progressPercentage) {
}
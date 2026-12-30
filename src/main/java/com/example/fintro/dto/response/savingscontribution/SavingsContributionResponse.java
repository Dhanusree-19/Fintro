package com.example.fintro.dto.response.savingscontribution;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record SavingsContributionResponse(
        Long id,
        BigDecimal amount,
        LocalDate contributionDate,
        String note,
        Long savingsGoalId,
        LocalDateTime createdAt) {
}
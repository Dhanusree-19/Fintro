package com.example.fintro.dto.request.savingscontribution;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record SavingsContributionCreateRequest(
        @NotNull(message = "Contribution amount must not be null")
        @Positive(message = "Contribution amount must be greater than zero")
        BigDecimal amount,
        @NotNull(message = "Contribution date must not be null")
        LocalDate contributionDate,
        @Size(max = 1000, message = "Contribution note must not exceed 1000 characters")
        String note) {
}
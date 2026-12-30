package com.example.fintro.dto.request.transaction;

import com.example.fintro.enums.TransactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionUpdateRequest(
        @NotBlank(message = "Transaction title must not be blank")
        @Size(max = 150, message = "Transaction title must not exceed 150 characters")
        String title,
        @NotNull(message = "Transaction amount must not be null")
        @Positive(message = "Transaction amount must be greater than zero")
        BigDecimal amount,
        @NotNull(message = "Transaction date must not be null")
        LocalDate transactionDate,
        @Size(max = 1000, message = "Transaction description must not exceed 1000 characters")
        String description,
        @NotNull(message = "Transaction type must not be null")
        TransactionType transactionType,
        @NotNull(message = "Category ID must not be null")
        Long categoryId) {
}
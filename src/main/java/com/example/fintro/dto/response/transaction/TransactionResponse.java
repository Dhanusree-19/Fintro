package com.example.fintro.dto.response.transaction;

import com.example.fintro.enums.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record TransactionResponse(
        Long id,
        String title,
        BigDecimal amount,
        LocalDate date,
        String description,
        TransactionType transactionType,
        Long categoryId,
        String categoryName,
        Long userId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
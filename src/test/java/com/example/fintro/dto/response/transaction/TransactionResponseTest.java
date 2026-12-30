package com.example.fintro.dto.response.transaction;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.fintro.enums.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class TransactionResponseTest {

    @Test
    void constructionStoresAndExposesExpectedValues() {
        BigDecimal amount = new BigDecimal("42.75");
        LocalDate date = LocalDate.of(2026, 12, 30);
        LocalDateTime createdAt = LocalDateTime.of(2026, 12, 30, 12, 15);
        LocalDateTime updatedAt = LocalDateTime.of(2026, 12, 30, 13, 45);
        TransactionResponse response = new TransactionResponse(
                21L, "Groceries", amount, date, "Weekly shop", TransactionType.EXPENSE,
                8L, "Food", 5L, createdAt, updatedAt);

        assertEquals(21L, response.id());
        assertEquals("Groceries", response.title());
        assertEquals(amount, response.amount());
        assertEquals(date, response.date());
        assertEquals("Weekly shop", response.description());
        assertEquals(TransactionType.EXPENSE, response.transactionType());
        assertEquals(8L, response.categoryId());
        assertEquals("Food", response.categoryName());
        assertEquals(5L, response.userId());
        assertEquals(createdAt, response.createdAt());
        assertEquals(updatedAt, response.updatedAt());
    }

    @Test
    void containsOnlyScalarResponseFieldsAndNoNestedEntities() {
        String[] componentNames = Arrays.stream(TransactionResponse.class.getRecordComponents())
                .map(component -> component.getName())
                .toArray(String[]::new);
        Class<?>[] componentTypes = Arrays.stream(TransactionResponse.class.getRecordComponents())
                .map(component -> component.getType())
                .toArray(Class<?>[]::new);

        assertArrayEquals(
                new String[] {
                        "id", "title", "amount", "date", "description", "transactionType",
                        "categoryId", "categoryName", "userId", "createdAt", "updatedAt"
                },
                componentNames);
        assertArrayEquals(
                new Class<?>[] {
                        Long.class, String.class, BigDecimal.class, LocalDate.class, String.class,
                        TransactionType.class, Long.class, String.class, Long.class,
                        LocalDateTime.class, LocalDateTime.class
                },
                componentTypes);
    }
}
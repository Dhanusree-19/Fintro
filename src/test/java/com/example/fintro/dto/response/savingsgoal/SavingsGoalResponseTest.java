package com.example.fintro.dto.response.savingsgoal;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class SavingsGoalResponseTest {

    @Test
    void constructionStoresAndExposesExpectedValues() {
        BigDecimal targetAmount = new BigDecimal("12000.50");
        LocalDate targetDate = LocalDate.of(2027, 12, 31);
        LocalDateTime createdAt = LocalDateTime.of(2026, 12, 30, 9, 10);
        LocalDateTime updatedAt = LocalDateTime.of(2026, 12, 30, 11, 25);
        SavingsGoalResponse response = new SavingsGoalResponse(
                14L, "Emergency fund", targetAmount, targetDate, "Unexpected expenses",
                6L, createdAt, updatedAt);

        assertEquals(14L, response.id());
        assertEquals("Emergency fund", response.title());
        assertEquals(targetAmount, response.targetAmount());
        assertEquals(targetDate, response.targetDate());
        assertEquals("Unexpected expenses", response.description());
        assertEquals(6L, response.userId());
        assertEquals(createdAt, response.createdAt());
        assertEquals(updatedAt, response.updatedAt());
    }

    @Test
    void containsOnlyScalarResponseFieldsAndNoNestedEntities() {
        String[] componentNames = Arrays.stream(SavingsGoalResponse.class.getRecordComponents())
                .map(component -> component.getName())
                .toArray(String[]::new);
        Class<?>[] componentTypes = Arrays.stream(SavingsGoalResponse.class.getRecordComponents())
                .map(component -> component.getType())
                .toArray(Class<?>[]::new);

        assertArrayEquals(
                new String[] {
                        "id", "title", "targetAmount", "targetDate", "description", "userId", "createdAt", "updatedAt"
                },
                componentNames);
        assertArrayEquals(
                new Class<?>[] {
                        Long.class, String.class, BigDecimal.class, LocalDate.class, String.class,
                        Long.class, LocalDateTime.class, LocalDateTime.class
                },
                componentTypes);
    }
}
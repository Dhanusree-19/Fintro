package com.example.fintro.dto.response.savingscontribution;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class SavingsContributionResponseTest {

    @Test
    void constructionStoresAndExposesExpectedValues() {
        BigDecimal amount = new BigDecimal("250.75");
        LocalDate contributionDate = LocalDate.of(2026, 12, 30);
        LocalDateTime createdAt = LocalDateTime.of(2026, 12, 30, 15, 20);
        SavingsContributionResponse response = new SavingsContributionResponse(
                31L, amount, contributionDate, "Monthly deposit", 12L, createdAt);

        assertEquals(31L, response.id());
        assertEquals(amount, response.amount());
        assertEquals(contributionDate, response.contributionDate());
        assertEquals("Monthly deposit", response.note());
        assertEquals(12L, response.savingsGoalId());
        assertEquals(createdAt, response.createdAt());
    }

    @Test
    void containsOnlyScalarResponseFieldsAndNoNestedEntities() {
        String[] componentNames = Arrays.stream(SavingsContributionResponse.class.getRecordComponents())
                .map(component -> component.getName())
                .toArray(String[]::new);
        Class<?>[] componentTypes = Arrays.stream(SavingsContributionResponse.class.getRecordComponents())
                .map(component -> component.getType())
                .toArray(Class<?>[]::new);

        assertArrayEquals(
                new String[] {"id", "amount", "contributionDate", "note", "savingsGoalId", "createdAt"},
                componentNames);
        assertArrayEquals(
                new Class<?>[] {Long.class, BigDecimal.class, LocalDate.class, String.class, Long.class, LocalDateTime.class},
                componentTypes);
    }
}